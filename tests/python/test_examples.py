import difflib
import os
import subprocess
import sys
from pathlib import Path

import pytest

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
CDSTORE = ROOT / "apps" / "cdstore" / "src"
BOOK = ROOT / "queries"
EXPECTED = HERE / "expected"

# (case name, working directory, argv): one expected/<name>.out per case.
CASES = [
    ("cdstore_genres", CDSTORE, ["cdstore.py", "genres"]),
    ("cdstore_genres_topn", CDSTORE, ["cdstore.py", "genres", "--topn", "3"]),
    ("cdstore_artists", CDSTORE, ["cdstore.py", "artists", "--topn", "5"]),
    ("cdstore_albums_id", CDSTORE, ["cdstore.py", "albums", "--id", "1"]),
    ("cdstore_albums_artist", CDSTORE,
     ["cdstore.py", "albums", "--artist", "Aerosmith"]),
    ("albums_aerosmith", CDSTORE, ["albums.py", "Aerosmith"]),
    ("albums_quote", CDSTORE, ["albums.py", "Guns N' Roses"]),
    ("book_albums_quote", BOOK / "03-writing-sql-queries" / "05-business-logic",
     ["02_02_albums.py", "Guns N' Roses"]),
    ("factbook_month", BOOK / "02-intro" / "02-usecase",
     ["04_02_factbook-month.py", "2017", "2"]),
]


def run(cwd, argv):
    env = dict(os.environ)
    env.setdefault("PGCONNSTRING", "")
    p = subprocess.run([sys.executable] + argv, cwd=cwd, env=env,
                       capture_output=True, text=True, timeout=120)
    return p.stdout + p.stderr


@pytest.mark.parametrize("name,cwd,argv", CASES, ids=[c[0] for c in CASES])
def test_output(name, cwd, argv, update):
    actual = run(cwd, argv)
    path = EXPECTED / (name + ".out")
    if update:
        assert "Traceback" not in actual, "refusing to record a crash:\n" + actual
        path.write_text(actual)
        return
    assert path.exists(), "no %s: run with --update to create it" % path
    expected = path.read_text()
    if actual != expected:
        diff = "".join(difflib.unified_diff(
            expected.splitlines(True), actual.splitlines(True),
            "expected/%s.out" % name, "actual"))
        pytest.fail("output differs from expected:\n" + diff, pytrace=False)


def test_book_copy_matches_application():
    """The book includes 02_02_albums.py; it must stay the app's albums.py."""
    assert ((BOOK / "03-writing-sql-queries" / "05-business-logic" /
             "02_02_albums.py").read_bytes() == (CDSTORE / "albums.py").read_bytes())


def test_buildsql_binds_parameters():
    """Unit test, no database: values are bound, never interpolated."""
    sys.path.insert(0, str(CDSTORE))
    import albums
    sql, params = albums.Track.buildsql(None, album_id=1, track_id=2)
    assert sql == ('select "track_id", "name", "milliseconds", "bytes", '
                   '"unit_price" from "track" where "album_id" = %s '
                   'and "track_id" = %s')
    assert params == (1, 2)
    _, params = albums.Artist.buildsql(None, name="Guns N' Roses")
    assert params == ("Guns N' Roses",)
