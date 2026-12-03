# Runs the book's Python examples (apps/cdstore, queries/**/*.py) against the
# compose postgres. See the `python` service in docker-compose.tools.yml.
FROM python:3.12-slim
COPY apps/cdstore/src/requirements.txt /tmp/requirements.txt
RUN pip install --no-cache-dir -r /tmp/requirements.txt
WORKDIR /usr/src/taop/cdstore/src
