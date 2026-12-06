"""Regression tests for the book's Python examples, in the style of
pg_regress / regresql: each case runs a program, and its output is compared
with a committed expected/<case>.out file.

    pytest tests/python                  # compare against expected/
    pytest tests/python --update         # (re)write expected/ from actual output

Review the diff of expected/ before committing an --update, as with
`regresql update`.
"""
import pytest


def pytest_addoption(parser):
    parser.addoption("--update", action="store_true",
                     help="rewrite tests/python/expected/*.out")


@pytest.fixture
def update(request):
    return request.config.getoption("--update")
