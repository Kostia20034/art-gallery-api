# Decisions

## Failed requests explain themselves
Wrong login returns 401 and invalid fields 400, each with a JSON `message`. An unknown email and a wrong password give the same answer.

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
Existing admins keep their role, because it is stored with the account. See
"No public accounts" for how a new database gets its admin.

**Why:** a personal email does not belong in public code.

## The gallery gets the whole collection in one list
`GET /api/v1/artworks/all` returns every artwork, newest first, with an optional
`?category=`. It is a single database query. The paged endpoints stay for the
admin list.

**Why:** the collection is small (9 works now, under 20 planned), so pages only
got in the way of browsing it. A separate endpoint leaves the paged answers unchanged for anything
that still uses them.

## No public accounts; login is for the admin only
`/api/v1/auth/register` is gone, and only admin accounts can log in. Old visitor
accounts get the same 401 as a wrong password. With `ADMIN_EMAIL` and
`ADMIN_PASSWORD` both set, a missing admin account is created at startup; an
existing account is never changed.

**Why:** visitors browse and send messages without an account, so sign-up only
created accounts that could do nothing. The startup account keeps a way to get
an admin on a new database without reopening sign-up.

## The About page is one row the admin edits
`GET /api/v1/about` is public and returns `{text, photoUrl}`, both empty until
the first save. `PUT /api/v1/about` is admin-only and replaces both. Paragraphs
in `text` are separated by a blank line. The photo is uploaded with the usual
`/api/v1/images/upload`, and only its `https://` address is stored here.

**Why:** Solomiia changes her bio herself from the dashboard, with no code change
or redeploy. One text field is the simplest thing to edit, and the photo reuses
the upload the artworks already have.

## The site moves to solomiia-art.me; the old address still works
The API accepts requests from `solomiia-art.me`, `www.solomiia-art.me` and the
old `solomia-art-gallery.vercel.app`.

**Why:** the artist spells her name Solomiia. Links with the old address were
already shared, so it must keep working. A custom domain is not covered by the
`*.vercel.app` rule, so without this the paintings would not load there.
