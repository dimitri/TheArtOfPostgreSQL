package main

import (
	"encoding/json"
	"testing"

	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgconn"
)

// fakeRows is a result set without a database behind it.
type fakeRows struct {
	pgx.Rows
	names  []string
	values [][]interface{}
	at     int
}

func (r *fakeRows) FieldDescriptions() []pgconn.FieldDescription {
	var out []pgconn.FieldDescription
	for _, n := range r.names {
		out = append(out, pgconn.FieldDescription{Name: n})
	}
	return out
}
func (r *fakeRows) Next() bool                     { r.at++; return r.at <= len(r.values) }
func (r *fakeRows) Values() ([]interface{}, error) { return r.values[r.at-1], nil }

// select x, array_agg(x) over(), array_agg(x) over(order by x) returns two
// columns called array_agg, and both have to reach the browser.
func TestColumnsOfTheSameNameAreAllReturned(t *testing.T) {
	columns, rows := readRows(&fakeRows{
		names:  []string{"x", "array_agg", "array_agg"},
		values: [][]interface{}{{1, []int{1, 2}, []int{1}}, {2, []int{1, 2}, []int{1, 2}}},
	})
	got, err := json.Marshal(QueryResult{Columns: columns, Rows: rows})
	if err != nil {
		t.Fatal(err)
	}
	want := `{"columns":["x","array_agg","array_agg"],"rows":[[1,[1,2],[1]],[2,[1,2],[1,2]]],"row_count":0,"timing_ms":0}`
	if string(got) != want {
		t.Errorf("got  %s\nwant %s", got, want)
	}
}
