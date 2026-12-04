FROM python:3.14-slim

ENV PYTHONDONTWRITEBYTECODE=1
ENV PYTHONUNBUFFERED=1

WORKDIR /app

COPY requirements.txt .

RUN pip install --no-cache-dir -r requirements.txt

RUN useradd --create-home asha

COPY *.py ./

RUN mkdir -p /app/image_cache \
    && chown -R asha:asha /app

USER asha

EXPOSE 8081

CMD ["gunicorn", \
     "--bind", "0.0.0.0:8081", \
     "--workers", "1", \
     "--threads", "4", \
     "--timeout", "90", \
     "--access-logfile", "-", \
     "--error-logfile", "-", \
     "app:app"]
