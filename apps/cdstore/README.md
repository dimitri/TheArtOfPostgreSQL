# cdstore

The *cdstore* application is a very simple wrapper on top of
the [Chinook](https://github.com/lerocha/chinook-database) database. The
Chinook data model represents a digital media store, including tables for
artists, albums, media tracks, invoices and customers.

The *cdstore* application allows to list useful information and reports on
top of the database, and also provides a way to generate some activity.

~~~
$ ./cdstore.py genres
               Genre | Count
---------------------+------
                Rock | 1297
               Latin | 579
               Metal | 374
  Alternative & Punk | 332
                Jazz | 130
            TV Shows | 93
               Blues | 81
           Classical | 74
               Drama | 64
            R&B/Soul | 61
              Reggae | 58
                 Pop | 48
          Soundtrack | 43
         Alternative | 40
         Hip Hop/Rap | 35
   Electronica/Dance | 30
         Heavy Metal | 28
               World | 28
    Sci Fi & Fantasy | 26
      Easy Listening | 24
              Comedy | 17
          Bossa Nova | 15
     Science Fiction | 13
       Rock And Roll | 12
               Opera | 1
~~~

## get data

~~~ shell
    curl -L -O https://raw.githubusercontent.com/lerocha/chinook-database/refs/heads/master/ChinookDatabase/DataSources/Chinook_PostgreSql.sql
~~~

## install

~~~ shell
$ pip3 install -r requirements.txt
$ export PGCONNSTRING="host=localhost port=5433 user=taop password=taop dbname=taop options=-csearch_path=chinook,public"
~~~

## run with Docker

No local Python needed, from the repository root:

~~~ shell
$ docker compose -f docker-compose.yml -f docker/docker-compose.tools.yml \
    run --rm python ./cdstore.py genres
~~~

## tests

Regression tests compare each example's output with committed
`tests/python/expected/*.out` files, the way `regresql` does (`--update`
rewrites them; review the diff). The Java examples have the same kind of
tests in `tests/java`, run through the `java` service.

~~~ shell
$ docker compose -f docker-compose.yml -f docker/docker-compose.tools.yml \
    run --rm -w /usr/src/taop python pytest -p no:cacheprovider tests/python
$ docker compose -f docker-compose.yml -f docker/docker-compose.tools.yml \
    run --rm java tests/java/run.sh
~~~
