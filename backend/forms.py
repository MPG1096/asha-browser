from urllib.parse import urljoin, urlsplit, quote


def extract_form(form, page_url):

    method = form.get("method", "get").lower()

    if method != "get":
        return []

    action = urljoin(
        page_url,
        form.get("action") or page_url
    )

    parsed = urlsplit(action)

    if parsed.scheme not in ("http", "https"):
        return []

    if parsed.username or parsed.password:
        return []

    def enc(value):
        return quote(str(value), safe="")

    lines = ["FORM|" + enc(action)]
    count = 0

    for field in form.find_all(
        ["input", "textarea", "select"]
    ):

        if count >= 20:
            break

        if field.has_attr("disabled"):
            continue

        name = field.get("name", "")

        if not name:
            continue

        kind = field.get("type", "text").lower()

        if kind == "password":
            return []

        label = (
            field.get("placeholder")
            or field.get("aria-label")
            or name
        )

        if field.name == "select":

            if field.has_attr("multiple"):
                continue

            options = []

            for option in field.find_all("option")[:30]:

                if option.has_attr("disabled"):
                    continue

                text = option.get_text(" ", strip=True)
                value = option.get("value", text)

                options.append(
                    enc(value) + ":" +
                    enc(text) + ":" +
                    ("1" if option.has_attr("selected") else "0")
                )

            if options:
                lines.append(
                    "SELECT|" + enc(name) + "|" +
                    enc(label) + "|" + ",".join(options)
                )

        elif kind == "hidden":

            lines.append(
                "HIDDEN|" + enc(name) + "|" +
                enc(field.get("value", ""))
            )

        elif kind in (
            "text", "search", "email",
            "number", "url", "tel"
        ) or field.name == "textarea":

            value = (
                field.get_text()
                if field.name == "textarea"
                else field.get("value", "")
            )

            lines.append(
                "INPUT|" + enc(name) + "|" +
                enc(label) + "|" + enc(value)
            )

        else:
            continue

        count += 1

    if count == 0:
        return []

    lines.append("SUBMIT|Submit")

    return lines
