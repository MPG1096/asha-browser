from forms import extract_form
from bs4 import BeautifulSoup, NavigableString, Tag
from urllib.parse import urljoin

MAX_BLOCKS = 150
MAX_TEXT = 12000
MAX_IMAGES = 5
MAX_LINKS = 60


def render_html(data, url):

    soup = BeautifulSoup(data, "html.parser")

    def clean(value):
        return " ".join(value.split()).replace("|", " ")

    title = clean(
        soup.title.get_text() if soup.title else url
    )

    main = (
        soup.find(id="mw-content-text")
        or soup.find("main")
        or soup.find("article")
        or soup.body
        or soup
    )

    for tag in main.find_all([
        "script", "style", "noscript",
        "iframe", "svg", "nav", "footer",
        "header"
    ]):
        tag.decompose()

    lines = [
        "TITLE|" + title,
        "URL|" + url
    ]

    text_count = 0
    image_count = 0
    link_count = 0

    def emit(kind, value):
        nonlocal text_count

        value = clean(value)

        if not value:
            return

        remaining = MAX_TEXT - text_count

        if remaining <= 0:
            return

        value = value[:remaining]

        lines.append(kind + "|" + value)
        text_count += len(value)

    def valid_url(value):
        if not value:
            return None

        value = urljoin(url, value)

        if not value.startswith(
            ("http://", "https://")
        ):
            return None

        if any(c in value for c in ("|", "\n", "\r")):
            return None

        return value

    def walk(node):

        nonlocal image_count, link_count

        if len(lines) >= MAX_BLOCKS:
            return

        if text_count >= MAX_TEXT:
            return

        if isinstance(node, NavigableString):
            emit("TEXT", str(node))
            return

        if not isinstance(node, Tag):
            return

        name = node.name

        if name == "form":
            records = extract_form(node, url)

            if len(lines) + len(records) <= MAX_BLOCKS:
                lines.extend(records)

            return


        if name in ("h1", "h2", "h3", "h4", "h5", "h6"):
            emit("HEADING", node.get_text(" ", strip=True))
            return

        if name == "img":

            if image_count >= MAX_IMAGES:
                return

            src = valid_url(
                node.get("data-src") or node.get("src")
            )

            if not src or ".svg" in src.lower():
                return

            alt = clean(node.get("alt") or "Image")

            lines.append(
                "IMAGE|" + alt[:100] + "|" + src
            )

            image_count += 1
            return

        if name == "a":

            label = clean(node.get_text(" ", strip=True))
            href = valid_url(node.get("href"))

            if href and label and link_count < MAX_LINKS:

                lines.append(
                    "LINK|" + label[:150] + "|" + href
                )

                link_count += 1

            elif label:
                emit("TEXT", label)

            for image in node.find_all("img"):
                walk(image)

            return

        if name == "tr":

            cells = [
                clean(cell.get_text(" ", strip=True))
                for cell in node.find_all(
                    ["td", "th"], recursive=False
                )
            ]

            if cells:
                emit("ROW", " : ".join(cells))

            return

        if name == "li":
            emit("BULLET", node.get_text(" ", strip=True))

            for link in node.find_all("a"):
                walk(link)

            return

        if name == "p" and not node.find(["a", "img"]):
            emit("PARAGRAPH", node.get_text(" ", strip=True))
            return

        if name == "br":
            lines.append("BREAK|")
            return

        if name == "hr":
            lines.append("DIVIDER|")
            return

        for child in node.children:
            walk(child)

    walk(main)

    return "\n".join(lines)
