from flask import Flask, request, Response
import requests
from bs4 import BeautifulSoup
from urllib.parse import urljoin, urlparse, quote
import ipaddress
import socket

app = Flask(__name__)

def plain(text):
    return Response(text, content_type="text/plain; charset=utf-8")

def validate_url(url):
    parsed = urlparse(url)
    if parsed.scheme not in ("http", "https"):
        raise ValueError("Unsupported URL")

    if not parsed.hostname:
        raise ValueError("Invalid hostname")

    for result in socket.getaddrinfo(parsed.hostname, None):
        ip = ipaddress.ip_address(result[4][0])
        if not ip.is_global:
            raise ValueError("Private addresses are blocked")

@app.route("/")
def home():
    return plain(
        "ASHA BROWSER v1.0\n\n"
        "Welcome to Asha Browser!\n"
        "Server is online.\n"
        "Connection successful."
    )

@app.route("/ping")
def ping():
    return plain("OK - Nokia connected successfully")

@app.route("/browse")
def browse():
    url = request.args.get("url", "").strip()

    if not url:
        return plain("Please enter a website.")

    if "://" not in url:
        url = "https://" + url

    try:
        validate_url(url)

        response = requests.get(
            url,
            headers={"User-Agent": "AshaBrowser/1.0"},
            timeout=15,
            allow_redirects=False,
            stream=True
        )

        if response.is_redirect:
            return plain("Redirect: " + urljoin(
                url, response.headers["Location"]
            ))

        response.raise_for_status()

        data = response.raw.read(
            500000, decode_content=True
        )

        soup = BeautifulSoup(data, "html.parser")

        for tag in soup([
            "script", "style", "noscript",
            "iframe", "svg"
        ]):
            tag.decompose()

        title = soup.title.get_text() if soup.title else url

        text = soup.get_text(
            separator="\n", strip=True
        )

        output = title + "\n\n" + text[:6000]
        output += "\n\n--- LINKS ---\n"

        for link in soup.find_all("a", href=True)[:20]:
            name = link.get_text(strip=True)
            href = urljoin(url, link["href"])

            if name and href.startswith(("http://", "https://")):
                output += name[:60] + "\n" + href + "\n\n"

        return plain(output)

    except Exception as e:
        return plain("Browser error: " + str(e))

@app.route("/search")
def search():
    query = request.args.get("q", "")
    return plain(
        "Search URL:\nhttps://www.google.com/search?q="
        + quote(query)
    )


@app.route("/v2/browse")
def browse_v2():
    url = request.args.get("url", "").strip()

    if not url:
        return plain("TITLE|Error\nTEXT|Enter a URL")

    if "://" not in url:
        url = "https://" + url

    try:
        for attempt in range(6):
            validate_url(url)

            with requests.get(
                url,
                headers={"User-Agent": "Mozilla/5.0"},
                timeout=15,
                allow_redirects=False,
                stream=True
            ) as response:

                if response.is_redirect:
                    url = urljoin(
                        url, response.headers["Location"]
                    )
                    continue

                response.raise_for_status()
                data = response.raw.read(
                    500000, decode_content=True
                )
                break
        else:
            raise ValueError("Too many redirects")

        soup = BeautifulSoup(data, "html.parser")

        for tag in soup([
            "script", "style", "noscript",
            "iframe", "svg"
        ]):
            tag.decompose()

        def clean(value):
            return " ".join(value.split()).replace("|", " ")

        title = clean(
            soup.title.get_text() if soup.title else url
        )

        lines = [
            "TITLE|" + title,
            "URL|" + url
        ]

        main = soup.find(id="mw-content-text") or soup.find("main") or soup.find("article") or soup

        body = clean(main.get_text(" ", strip=True))
        lines.append("TEXT|" + body[:8000])

        seen = set()

        for link in main.find_all("a", href=True):
            name = clean(link.get_text(" ", strip=True))
            href = urljoin(url, link["href"])

            if not name or href in seen:
                continue

            if not href.startswith(("http://", "https://")):
                continue

            if "|" in href or "\n" in href or "\r" in href:
                continue

            seen.add(href)
            lines.append("LINK|" + name[:100] + "|" + href)

            if len(seen) >= 40:
                break


        image_count = 0
        image_seen = set()

        for img in main.find_all("img"):
            src = img.get("data-src") or img.get("src")

            if not src:
                continue

            image_url = urljoin(url, src)

            if not image_url.startswith(
                ("http://", "https://")
            ):
                continue

            if image_url in image_seen:
                continue

            if "|" in image_url:
                continue

            if chr(10) in image_url or chr(13) in image_url:
                continue

            if ".svg" in image_url.lower():
                continue

            alt = clean(img.get("alt", "") or "Image")

            lines.append(
                "IMAGE|" + alt[:100] + "|" + image_url
            )

            image_seen.add(image_url)
            image_count += 1

            if image_count >= 5:
                break

        return plain("\n".join(lines))

    except Exception as e:
        return plain(
            "TITLE|Error\nTEXT|" +
            str(e).replace("\n", " ")
        )


from PIL import Image, ImageOps
from io import BytesIO
from flask import Response

Image.MAX_IMAGE_PIXELS = 12000000

@app.route("/v2/image")
def browser_image():
    url = request.args.get("url", "").strip()

    try:
        for attempt in range(5):
            validate_url(url)

            with requests.get(
                url,
                headers={"User-Agent": "AshaBrowser/2.1 (Personal Java ME browser project)"},
                timeout=12,
                stream=True,
                allow_redirects=False
            ) as response:

                if response.is_redirect:
                    url = urljoin(
                        url, response.headers["Location"]
                    )
                    continue

                response.raise_for_status()

                data = response.raw.read(
                    2000001, decode_content=True
                )

                if len(data) > 2000000:
                    raise ValueError("Image too large")

                break
        else:
            raise ValueError("Too many redirects")

        with Image.open(BytesIO(data)) as source:
            if source.width * source.height > 12000000:
                raise ValueError("Image dimensions too large")

            image = ImageOps.exif_transpose(source)
            image.thumbnail((200, 160))
            image = image.convert("RGB")
            image = image.quantize(colors=64)

            output = BytesIO()
            image.save(
                output,
                format="PNG",
                optimize=True
            )

        return Response(
            output.getvalue(),
            mimetype="image/png"
        )

    except Exception as e:
        import traceback
        traceback.print_exc()
        return Response(
            "Image unavailable",
            status=400,
            mimetype="text/plain"
        )


import hashlib
import time
from pathlib import Path
from threading import Lock

CACHE_DIR = Path(__file__).resolve().parent / "image_cache"
CACHE_DIR.mkdir(exist_ok=True)

IMAGE_CACHE_TTL = 86400
IMAGE_FAILURE_TTL = 900

image_lock = Lock()
image_failures = {}

@app.route("/v2/cached-image")
def cached_browser_image():
    url = request.args.get("url", "").strip()

    if not url:
        return Response("Missing URL", status=400)

    key = hashlib.sha256(url.encode()).hexdigest()
    path = CACHE_DIR / (key + ".png")

    with image_lock:
        now = time.time()

        if path.exists():
            if now - path.stat().st_mtime < IMAGE_CACHE_TTL:
                return Response(
                    path.read_bytes(),
                    mimetype="image/png",
                    headers={"X-Image-Cache": "HIT"}
                )

        if image_failures.get(key, 0) > now:
            return Response(
                "Image temporarily unavailable",
                status=503
            )

        result = browser_image()

        if result.status_code == 200:
            path.write_bytes(result.get_data())
            result.headers["X-Image-Cache"] = "MISS"
            image_failures.pop(key, None)
        else:
            image_failures[key] = now + IMAGE_FAILURE_TTL

        return result


@app.route("/v2/test-page")
def browser_test_page():
    return plain(
        "TITLE|Asha Browser Test Page\n"
        "URL|https://example.com\n"
        "TEXT|Welcome to Asha Browser 2.1. "
        "This page tests graphical rendering.\n"
        "IMAGE|PNG Test|https://httpbin.org/image/png\n"
        "IMAGE|JPEG Test|https://httpbin.org/image/jpeg\n"
        "LINK|Example Domain|https://example.com\n"
        "LINK|Wikipedia|https://en.wikipedia.org\n"
    )


from renderer import render_html

@app.route("/v3/browse")
def browse_v3():

    url = request.args.get("url", "").strip()

    if not url:
        return plain("TITLE|Error\nTEXT|Enter a URL")

    if "://" not in url:
        url = "https://" + url

    try:

        for attempt in range(6):

            validate_url(url)

            with requests.get(
                url,
                headers={
                    "User-Agent": "AshaBrowser/2.2"
                },
                timeout=15,
                stream=True,
                allow_redirects=False
            ) as response:

                if response.is_redirect:

                    url = urljoin(
                        url, response.headers["Location"]
                    )

                    continue

                response.raise_for_status()

                data = response.raw.read(
                    1000000,
                    decode_content=True
                )

                break

        else:
            raise ValueError("Too many redirects")

        return plain(render_html(data, url))

    except Exception as e:

        return plain(
            "TITLE|Error\nTEXT|" +
            str(e).replace("\n", " ")
        )


@app.route("/v3/test-form")
def test_browser_form():

    html = """
    <html>
    <head><title>Browser Form Test</title></head>
    <body>
        <h1>Asha Browser 2.3</h1>
        <p>Test search and dropdown fields.</p>

        <form action="https://www.google.com/search"
              method="get">

            <input type="text"
                   name="q"
                   placeholder="Search Google">

            <select name="num">
                <option value="10">10 results</option>
                <option value="20">20 results</option>
                <option value="50">50 results</option>
            </select>

            <input type="hidden" name="hl" value="en">

            <button type="submit">Search</button>

        </form>
    </body>
    </html>
    """

    return plain(
        render_html(html, "asha:forms")
    )


from downloads import download_file

@app.route("/v4/download")
def browser_download():

    url = request.args.get("url", "").strip()

    if not url:
        return Response("Missing URL", status=400)

    return download_file(url, validate_url)

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=8081)
