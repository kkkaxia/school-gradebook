"""Takes the pictures for the README from the running demo: docs/screens/*.png and docs/demo.gif.

docker compose up -d --build --wait
python tools/screenshots.py

The last step adds a real grade, so start from a fresh database: docker compose down -v. Needs Google Chrome.
"""

import argparse
import io
import os
from pathlib import Path

from PIL import Image
from playwright.sync_api import Browser, Page, sync_playwright

DOCS = Path(__file__).resolve().parents[1] / "docs"
SIZE = {"width": 1200, "height": 750}
GIF_WIDTH = 900
PASSWORD = os.environ.get("DEMO_PASSWORD", "demo-school")


class Recorder:
    """Collects frames for the GIF, each with its own time on screen."""

    def __init__(self) -> None:
        self.frames: list[Image.Image] = []
        self.times: list[int] = []

    def add(self, page: Page, milliseconds: int) -> None:
        image = Image.open(io.BytesIO(page.screenshot())).convert("RGB")
        height = round(image.height * GIF_WIDTH / image.width)
        self.frames.append(image.resize((GIF_WIDTH, height), Image.Resampling.LANCZOS))
        self.times.append(milliseconds)

    def save(self, path: Path) -> None:
        # One palette for all frames, otherwise the background flickers.
        joined = Image.new("RGB", (GIF_WIDTH, sum(f.height for f in self.frames)))
        top = 0
        for frame in self.frames:
            joined.paste(frame, (0, top))
            top += frame.height
        palette = joined.quantize(128)
        frames = [f.quantize(palette=palette, dither=Image.Dither.NONE) for f in self.frames]
        frames[0].save(path, save_all=True, append_images=frames[1:], duration=self.times, loop=0, optimize=True)


def settle(page: Page) -> None:
    """Vaadin draws after the answer arrives, so wait until its indicator is gone."""
    page.wait_for_function("() => window.Vaadin?.Flow && !document.querySelector('.v-loading-indicator.delay')")
    page.wait_for_timeout(700)


def log_in(browser: Browser, base: str, login: str, recorder: Recorder | None = None) -> Page:
    page = browser.new_context(viewport=SIZE, locale="pl-PL").new_page()
    page.goto(f"{base}/login")
    page.locator("input[name=username]").fill(f"{login}@example.com")
    page.locator("input[name=password]").fill(PASSWORD)
    if recorder:
        recorder.add(page, 1200)
    page.get_by_role("button", name="Zaloguj").click()
    page.wait_for_url(lambda url: "login" not in url)
    settle(page)
    return page


def open_page(page: Page, name: str) -> None:
    page.locator("vaadin-side-nav-item", has_text=name).click()
    settle(page)


def shot(page: Page, name: str) -> None:
    page.mouse.move(0, 0)
    page.screenshot(path=DOCS / "screens" / f"{name}.png")


def screens(browser: Browser, base: str) -> None:
    page = browser.new_context(viewport=SIZE, locale="pl-PL").new_page()
    page.goto(f"{base}/login")
    page.locator("input[name=username]").wait_for()
    settle(page)
    shot(page, "login")

    page = log_in(browser, base, "teacher")
    open_page(page, "Dziennik")
    shot(page, "journal")

    page = log_in(browser, base, "student")
    open_page(page, "Plan zajęć")
    shot(page, "timetable")


def grade_story(browser: Browser, base: str) -> None:
    """A teacher gives a grade, the pupil sees it."""
    recorder = Recorder()
    page = log_in(browser, base, "teacher", recorder)
    open_page(page, "Dziennik")
    recorder.add(page, 1800)
    page.get_by_role("button", name="Nowa ocena: Zofia Brzoza").click()
    settle(page)
    recorder.add(page, 900)
    page.get_by_role("combobox", name="Ocena").click()
    settle(page)
    recorder.add(page, 900)
    page.locator("vaadin-combo-box-item").get_by_text("6", exact=True).click()
    page.get_by_role("spinbutton", name="Waga").fill("5")
    page.get_by_role("textbox", name="Komentarz").fill("Konkurs")
    settle(page)
    recorder.add(page, 1500)
    page.get_by_role("button", name="Zapisz").click()
    settle(page)
    recorder.add(page, 2500)

    page = log_in(browser, base, "student", recorder)
    open_page(page, "Moje dane")
    recorder.add(page, 2000)
    page.get_by_text("Matematyka").first.click()
    settle(page)
    recorder.add(page, 3500)
    shot(page, "pupil")
    recorder.save(DOCS / "demo.gif")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--base", default="http://localhost:8080")
    base = parser.parse_args().base
    (DOCS / "screens").mkdir(parents=True, exist_ok=True)
    with sync_playwright() as playwright:
        browser = playwright.chromium.launch(channel="chrome", args=["--disable-gpu"])
        screens(browser, base)
        grade_story(browser, base)
        browser.close()


if __name__ == "__main__":
    main()
