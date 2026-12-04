import requests

from flask import Response
from urllib.parse import urljoin

MAX_DOWNLOAD = 5 * 1024 * 1024


def download_file(url, validate_url):

    try:

        for attempt in range(6):

            validate_url(url)

            with requests.get(
                url,
                headers={"User-Agent": "AshaBrowser/2.4"},
                timeout=(10, 30),
                stream=True,
                allow_redirects=False
            ) as response:

                if response.is_redirect:

                    url = urljoin(
                        url,
                        response.headers["Location"]
                    )

                    continue

                response.raise_for_status()

                length = response.headers.get(
                    "Content-Length"
                )

                if length and int(length) > MAX_DOWNLOAD:
                    return Response(
                        "File exceeds 5 MB limit",
                        status=413
                    )

                data = bytearray()

                for chunk in response.iter_content(8192):

                    if len(data) + len(chunk) > MAX_DOWNLOAD:
                        return Response(
                            "File exceeds 5 MB limit",
                            status=413
                        )

                    data.extend(chunk)

                return Response(
                    bytes(data),
                    mimetype="application/octet-stream",
                    headers={
                        "Content-Disposition":
                            'attachment; filename="download.bin"',
                        "Cache-Control": "no-store"
                    }
                )

        return Response(
            "Too many redirects",
            status=400
        )

    except Exception as e:

        print("Download error:", str(e))

        return Response(
            "Download unavailable",
            status=502
        )
