# Runs the book's Python examples (apps/cdstore, queries/**/*.py) and their
# regression tests (tests/python) against the compose postgres. See the
# `python` service in docker-compose.tools.yml.
FROM python:3.13-slim
COPY apps/cdstore/src/requirements.txt apps/cdstore/src/requirements-test.txt /tmp/py/
RUN pip install --no-cache-dir -r /tmp/py/requirements-test.txt
ENV PYTHONDONTWRITEBYTECODE=1
WORKDIR /usr/src/taop/apps/cdstore/src
