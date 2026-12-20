# Decisions

## Failed requests explain themselves
Wrong login returns 401, a taken email 409 and invalid fields 400, each with a
JSON `message`. An unknown email and a wrong password give the same answer.

**Why:** these used to end as an empty 403, so the website could not tell the
user what went wrong. The identical login answer avoids revealing which emails
have accounts.
