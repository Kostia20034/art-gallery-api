# Decisions

## Failed requests explain themselves
Wrong login returns 401, a taken email 409 and invalid fields 400, each with a
JSON `message`. An unknown email and a wrong password give the same answer.

**Why:** these used to end as an empty 403, so the website could not tell the
user what went wrong. The identical login answer avoids revealing which emails
have accounts.

## Only the admin can read contact messages
**Why:** any registered account could read them, including names and emails.

## Tests use an in-memory H2 database
`./mvnw spring-boot:test-run` starts the whole API on it too.

**Why:** tests run anywhere, including on GitHub, and cannot touch the live
database. H2 is not PostgreSQL, so database-specific changes still need a check on
the real one.

## The admin email comes from `ADMIN_EMAIL`
If it is not set, the API still starts but no new account becomes admin. Existing
admins keep their role, because it is stored with the account.

**Why:** a personal email does not belong in public code.

## The gallery gets the whole collection in one list
`GET /api/v1/artworks/all` returns every artwork, newest first, with an optional
`?category=`. It is a single database query. The paged endpoints stay for the
admin list.

**Why:** the collection is about 18 works, so pages only got in the way of
browsing it. A separate endpoint leaves the paged answers unchanged for anything
that still uses them.
