# Business rules

## Events
- Titles are required (120 characters); organizers (100), type, format, start (UTC), and capacity (1–10,000) are required.
- Optional price defaults to €0.00. Accept nonnegative amounts up to €99,999,999.99 with at most two fractional digits.
  Empty locations default to **Virtual campus** online and **Main campus** on campus; location limit is 150 characters.
- Description defaults to empty (1,000 characters maximum). At most eight tags, up to 32 characters each;
  trim and deduplicate, preserving order. An omitted or empty tag list is valid.
- Workshop, conference and hackathon get distinct tracks. Online resources must agree on `ONLINE`; physical resources on `PHYSICAL`.
- Duplicate preserves the configuration, including its original date and cloned tags, but not database identity, status, agenda,
  reservations, or subscriber history. The copy starts `SCHEDULED`. Default title: original (shortened if needed) + ` (copy)`.
