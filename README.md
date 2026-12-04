<img width="600" height="450" alt="WKGCKajNBwLxyqPLUyyaDwHGyz3IxdJ340D-8tFijv2kswcE7iAS9SVhGD3mxpIiiR06zgYeG_6vrqUnIPpjLBWFLu9uyy5gCIBIvu5vJ58F5KImG3gY6rTrbsVvlV6NIXxipgX-5kg7jKa_41AmVjbXFWNqXGYdmYbA77fODaol-xvGOCQh_Af8p6JKoyvy" src="https://github.com/user-attachments/assets/225868f3-d206-4766-ae4d-11ab2be39344" />
<img width="550" height="550" alt="rTUgy8lxyEbIcSGeCG0tiPkr8uToZAUxsx2DqJsMuNJnfNOdpbVpWpDcnTcMp1-Yhb-tSo1LwZDzZnDwtoyjs4qx3jCjre0RHEfK_FXDdj-xzwH8lUgB-66Fxg9eBS1056cAjFZkJdTE1CBphFMXMW7Y94PiOQyA9WAFeFxwNbaqanAwd3s2V2u8WoAPq_Nl" src="https://github.com/user-attachments/assets/be5c0f86-e22c-442b-83cb-74b731b00258" />

# Asha Browser

**Bringing the modern web back to legacy mobile phones.**

Asha Browser is an experimental, lightweight web browser designed for the Nokia Asha 501 and potentially other compatible Java ME devices.

The project bridges legacy mobile hardware and modern internet technologies using a server-side web rendering engine. Instead of processing modern HTML, HTTPS and complex webpages directly on the phone, the backend retrieves and transforms website content into a lightweight format that the mobile application can display.

## Features

- Modern website access through a Python rendering proxy
- Custom touchscreen browser interface
- URL navigation and web search
- Inline image rendering and optimization
- Multiple browser tabs
- Bookmarks and persistent browsing history
- Back, forward and refresh navigation
- Interactive GET-based HTML forms
- Native file downloads using JSR-75
- Light and dark themes
- Lazy image loading
- Momentum scrolling
- Memory-efficient page and image caching
- Dockerized backend with Gunicorn
- Classic interface fallback

## Technology Stack

| Layer | Technology |
|---|---|
| Mobile application | Java ME |
| Device compatibility | CLDC 1.1, MIDP 2.0 |
| Mobile UI | LCDUI, Canvas |
| Backend | Python, Flask |
| HTML processing | BeautifulSoup |
| HTTP requests | Requests |
| Image optimization | Pillow |
| Application server | Gunicorn |
| Containerization | Docker, Docker Compose |
| Build system | ECJ, ProGuard, Java 8 |

## Architecture

```text
Nokia Asha 501
      |
      | Wi-Fi / HTTP (trusted LAN)
      |
Python Rendering Proxy
      |
      +-- Website Fetcher
      +-- HTML Rendering Engine
      +-- Image Optimization
      +-- Cache Management
      +-- Download Service
      |
      | HTTPS
      |
Modern Websites
```

## Getting Started

Clone the repository and navigate to the backend directory.

```bash
git clone <repository-url>
cd asha-browser/backend
```

### Run using Python

```bash
python3 -m venv venv
source venv/bin/activate
pip install -r requirements.txt

python -m flask --app app run \
  --host=0.0.0.0 \
  --port=8081 \
  --no-reload
```

### Run using Docker

```bash
docker compose up -d --build
docker compose ps
```

Configure the Docker port binding for your own trusted local network before connecting a mobile device.

### Configure the mobile application

1. Install the Asha Browser JAR on a compatible device.
2. Connect the phone and backend computer to the same Wi-Fi network.
3. Open browser settings.
4. Enter the backend computer's local IP address and port.
5. Save the settings and start browsing.

## Development Status

- Mobile application: V3.0.5
- Containerized backend: V3.1.1
- Tested device: Nokia Asha 501

## Current Limitations

- Requires a separately running backend.
- Does not execute client-side JavaScript.
- Modern authentication and complex web applications are not fully supported.
- Video streaming is not currently supported.
- Compatibility with other Java ME devices has not been verified.
- Public internet deployment requires additional security hardening.

## Roadmap

- Connection recovery and timeout handling
- Secure cloud-hosted backend
- Browsing without a local computer
- Mobile data connectivity testing
- Server-side JavaScript rendering
- Improved website compatibility
- Support for additional legacy devices
- Optional AI-assisted browsing

## Security

The current backend is intended for trusted local networks and development purposes. Do not expose it directly to the public internet.

Avoid entering passwords, financial information or other sensitive data through the experimental browser.

## Contributing

Contributions, compatibility reports, bug reports and suggestions are welcome.

## Disclaimer

This is an independent experimental project and is not affiliated with Nokia, Microsoft or Opera.

Built to explore legacy computing, software engineering and the possibilities of extending the useful life of older hardware.
