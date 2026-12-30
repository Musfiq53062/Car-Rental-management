"""Exercise the actual synthetic browser demo with Playwright and a local static server."""
from pathlib import Path
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from threading import Thread
import datetime
import os
from playwright.sync_api import sync_playwright, expect

root = Path(__file__).resolve().parents[1]
server = ThreadingHTTPServer(("127.0.0.1", 0), partial(SimpleHTTPRequestHandler, directory=str(root)))
Thread(target=server.serve_forever, daemon=True).start()
url = f"http://127.0.0.1:{server.server_port}/"
errors = []
try:
    with sync_playwright() as p:
        with p.chromium.launch() as browser:
            context = browser.new_context(viewport={"width": 1440, "height": 900})
            page = context.new_page()
            page.on("pageerror", lambda e: errors.append(str(e)))
            page.goto(url)
            expect(page.locator(".vehicle-card")).to_have_count(6)
            expect(page.locator("#reserve")).to_be_disabled()
            page.locator("#search").fill("SUV")
            expect(page.locator(".vehicle-card")).to_have_count(2)
            page.locator("#search").fill("<img>")
            expect(page.locator(".vehicle-card")).to_have_count(0)
            page.locator("#search").fill("")
            page.locator("#type").select_option("Sedan")
            expect(page.locator(".vehicle-card")).to_have_count(1)
            page.locator("#type").select_option("all")
            pickup = datetime.date.fromisoformat(page.locator("#pickup").input_value())
            page.locator("#return").fill(pickup.isoformat())
            expect(page.locator("#date-status")).to_contain_text("later")
            expect(page.get_by_role("button", name="Select City Compact")).to_be_disabled()
            page.locator("#return").fill((pickup+datetime.timedelta(days=2)).isoformat())
            page.get_by_role("button",name="Select City Compact").click()
            expect(page.locator("#selected-card")).to_contain_text("City Compact")
            expect(page.locator("#selected-card")).to_contain_text("4,400")
            expect(page.locator("#reserve")).to_be_disabled()
            page.locator("#confirm").check()
            expect(page.locator("#reserve")).to_be_enabled()
            page.locator("#reserve").click()
            expect(page.locator("#booking-status")).to_contain_text("Demo reservation confirmed")
            expect(page.locator("#nav-count")).to_have_text("1")
            expect(page.get_by_role("button", name="Select City Compact")).to_be_disabled()
            expect(page.locator(".reservation")).to_have_count(1)
            page.reload()
            expect(page.locator("#nav-count")).to_have_text("1")
            expect(page.locator(".reservation")).to_have_count(1)
            page.locator(".reservation .cancel").click()
            expect(page.locator(".reservation .state")).to_have_text("Cancelled")
            expect(page.locator("#nav-count")).to_have_text("0")
            expect(page.get_by_role("button", name="Select City Compact")).to_be_enabled()
            page.get_by_role("button", name="Select City Compact").click()
            page.locator("#confirm").check()
            page.locator("#reserve").click()
            expect(page.locator(".reservation")).to_have_count(2)
            page.once("dialog", lambda d: d.accept())
            page.locator("#reset").click()
            expect(page.locator(".reservation")).to_have_count(0)
            page.reload()
            expect(page.locator("#nav-count")).to_have_text("0")
            assert page.evaluate("Object.keys(localStorage).every(key => key==='car-rental-demo:v1')")
            for w in [320,375,430,768,1024,1440,1920]:
                page.set_viewport_size({"width":w,"height":860})
                dims=page.evaluate("({actual:document.documentElement.scrollWidth, viewport:innerWidth})")
                assert dims["actual"]<=dims["viewport"]+1, (w,dims)
                expect(page.locator(".vehicle-card")).to_have_count(6)
            page.set_viewport_size({"width":390,"height":844})
            page.get_by_role("button",name="Select Premium SUV").click()
            expect(page.locator("#selected-card")).to_contain_text("Premium SUV")
            page.locator("#confirm").check()
            page.locator("#reserve").click()
            expect(page.locator("#nav-count")).to_have_text("1")
            assert not errors, errors
            page.once("dialog", lambda d: d.accept())
            page.locator("#reset").click()
            context.close()
    print("Browser checks passed: search, filter, date validation, quote, confirmation, overlap, persistence, cancellation, reset, 320–1920px layout, mobile booking and no JS errors.")
finally:
    server.shutdown()
