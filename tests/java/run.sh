#!/bin/sh
# Regression tests for the book's Java/JDBC examples, in the style of
# pg_regress / regresql: compile and run each case, compare its output with
# expected/<case>.out.
#
#   tests/java/run.sh            # compare against expected/
#   UPDATE=1 tests/java/run.sh   # (re)write expected/ from actual output
#
# Needs a JDK, the pgjdbc jar on CLASSPATH and a database reachable through
# JDBC_URL / JDBC_USER / JDBC_PASSWORD (see the `java` compose service).
set -u
here=$(cd "$(dirname "$0")" && pwd)
root=$(cd "$here/../.." && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
failed=0

# Compare (or update) the output of one case.
check() {
    name=$1 out=$2
    if [ -n "${UPDATE:-}" ]; then
        cp "$out" "$here/expected/$name.out"; echo "update   $name"; return
    fi
    if diff -u "$here/expected/$name.out" "$out" > "$work/diff" 2>&1; then
        echo "ok       $name"
    else
        echo "FAILED   $name"; cat "$work/diff"; failed=1
    fi
}

# Only the program's stdout and the Logger's SEVERE/WARNING messages are
# compared: stack traces and timestamps are not stable.
run_class() {
    (cd "$1" && java "$2" 2> "$work/stderr")
    grep -E '^(SEVERE|WARNING):' "$work/stderr"
}

# 1. Complete programs under data/f1db.
for f in Select SelectExtra SelectStar; do
    d="$work/$f"; mkdir -p "$d"
    javac -d "$d" "$root/data/f1db/$f.java" || { echo "FAILED   $f (compile)"; failed=1; continue; }
    run_class "$d" "$f" > "$work/$f.out"
    check "$f" "$work/$f.out"
done

# 2. Book fragments: wrap the try/catch blocks in the declarations the book
# elides, and print the SQLException the book's "// logger code" stands for.
for frag in 02_01_01 02_01_04; do
    d="$work/frag_$frag"; mkdir -p "$d"
    {
        echo 'import java.sql.*;'
        echo 'public class Frag {'
        echo '  public static void main(String[] a) {'
        echo '    Connection con = null; Statement st = null; ResultSet rs = null;'
        echo '    String url = System.getenv("JDBC_URL");'
        echo '    String user = System.getenv("JDBC_USER");'
        echo '    String password = System.getenv("JDBC_PASSWORD");'
        sed 's|// logger code|System.out.println("SQLException: " + ex.getMessage());|' \
            "$root/queries/04-sql-select/14-sql-101/$frag.java"
        echo '  }'
        echo '}'
    } > "$d/Frag.java"
    javac -d "$d" "$d/Frag.java" || { echo "FAILED   $frag (compile)"; failed=1; continue; }
    (cd "$d" && java Frag 2>&1) > "$work/$frag.out"
    check "fragment_$frag" "$work/$frag.out"
done

exit $failed
