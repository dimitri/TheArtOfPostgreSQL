# helper script

TOOLS = docker compose -f docker-compose.yml -f docker/docker-compose.tools.yml

build:
	docker compose build

up: build
	docker compose run -d postgres

load-data: up
	docker compose run --rm taop load-data

commitlog: up
	docker compose run --rm taop commitlog

psql: up
	docker compose run --rm -it --remove-orphans psql

clean:
	docker compose down -v

.PHONY: build load-data commitlog psql clean

# Example programs and their regression tests (tests/python, tests/java):
# expected-output files, compared like regresql does. Start postgres on
# demand; `make update-tests` rewrites expected/ -- review the diff.
test: test-python test-java

test-python:
	$(TOOLS) run --rm -w /usr/src/taop python pytest -p no:cacheprovider tests/python

test-java:
	$(TOOLS) run --rm java java tests/java/Regress.java

update-tests:
	$(TOOLS) run --rm -w /usr/src/taop python pytest -p no:cacheprovider tests/python --update
	$(TOOLS) run --rm java java tests/java/Regress.java --update

# make python ARGS='./albums.py "Guns N'"'"' Roses"'
python:
	$(TOOLS) run --rm python $(ARGS)

.PHONY: test test-python test-java update-tests python
