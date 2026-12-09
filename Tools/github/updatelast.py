#!/usr/bin/env python3
"""List commits from gitlab.com/single-player/rs2 newer than the last rs2-game commit.

Keep this file inside a local clone of rs2 and run "git pull" first.

Usage:
    python updatelast.py
    python updatelast.py --since 2026-11-01
    python updatelast.py -o CHANGES.md
"""

import argparse
import json
import os
import re
import subprocess
import sys
import time
import urllib.error
import urllib.request
from datetime import datetime, timezone
from pathlib import Path

GITHUB_REPO = "szumaster3/rs2-game"
GITLAB_PROJECT = "single-player/rs2"


def get_json(url, headers=None, retries=8):
    request = urllib.request.Request(
        url, headers={"User-Agent": "rs2-changelog", **(headers or {})}
    )
    for attempt in range(retries + 1):
        try:
            with urllib.request.urlopen(request, timeout=30) as response:
                return json.load(response), response.headers
        except urllib.error.HTTPError as error:
            if error.code != 429 or attempt == retries:
                raise
            retry_after = error.headers.get("Retry-After", "")
            wait = (
                int(retry_after) if retry_after.isdigit() else min(5 * 2**attempt, 60)
            )
            print(f"Rate limited, retrying in {wait} s...", flush=True)
            time.sleep(wait)


def parse_date(text):
    date = datetime.fromisoformat(text.replace("Z", "+00:00"))
    return date if date.tzinfo else date.replace(tzinfo=timezone.utc)


def last_github_update():
    headers = {}
    if token := os.getenv("GITHUB_TOKEN"):
        headers["Authorization"] = f"Bearer {token}"
    commits, _ = get_json(
        f"https://api.github.com/repos/{GITHUB_REPO}/commits?per_page=1", headers
    )
    return parse_date(commits[0]["commit"]["committer"]["date"])


def gitlab_commits(since=None, until=None):
    """Read commits from the local rs2 clone that contains this script (newest first)."""
    print("Reading commits from the local clone...", flush=True)
    try:
        log = subprocess.run(
            [
                "git",
                "log",
                "--encoding=UTF-8",
                "--format=%h%x1f%H%x1f%an%x1f%cI%x1f%B%x1e",
                "HEAD",
            ],
            cwd=Path(__file__).resolve().parent,
            capture_output=True,
            check=True,
        ).stdout.decode("utf-8", errors="replace")
    except FileNotFoundError:
        sys.exit("Git was not found in PATH")
    except subprocess.CalledProcessError as error:
        sys.exit(f"Git error: {error.stderr.decode(errors='replace').strip()}")

    commits = []
    for record in log.split("\x1e"):
        if not record.strip():
            continue
        short_id, full_id, author, date, message = record.lstrip("\n").split("\x1f", 4)
        committed = parse_date(date)
        if since and not since < committed <= until:
            continue
        commits.append(
            {
                "short_id": short_id,
                "title": message.strip().split("\n", 1)[0],
                "message": message,
                "author_name": author,
                "committed_date": date,
                "web_url": f"https://gitlab.com/{GITLAB_PROJECT}/-/commit/{full_id}",
            }
        )
    return sorted(commits, key=lambda c: parse_date(c["committed_date"]), reverse=True)


def escape(text):
    return re.sub(r"([\\`*_\[\]<>#|~@])", r"\\\1", text)


def render(commits, since, until):
    lines = [
        f"# Updates in {GITLAB_PROJECT} compared to {GITHUB_REPO}",
        "",
        f"**Range (UTC):** {since.astimezone(timezone.utc):%Y-%m-%d %H:%M} - {until:%Y-%m-%d %H:%M}  ",
        f"**Commit count:** {len(commits)}",
    ]
    if not commits:
        lines += ["", "No new commits."]

    day = None
    for commit in commits:
        date = parse_date(commit["committed_date"]).astimezone(timezone.utc)
        if date.date() != day:
            day = date.date()
            lines += ["", f"## {day}", ""]
        lines.append(
            f"- [`{commit['short_id']}`]({commit['web_url']}) **{escape(commit['title'])}** "
            f"- *{escape(commit['author_name'])}, {date:%H:%M}*"
        )
        body = [
            line.strip()
            for line in commit["message"].strip().splitlines()[1:]
            if line.strip()
        ]
        if body:
            lines.append("")
            # bullet markers from the commit message become nested list items
            lines += [f"  - {escape(re.sub(r'^[-*+] +', '', line))}" for line in body]
            lines.append("")

    return "\n".join(lines).rstrip() + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--since", help="custom start date (YYYY-MM-DD, UTC)")
    parser.add_argument("-o", "--output", default="rs2_updates.md", help="output file")
    args = parser.parse_args()

    try:
        since = parse_date(args.since) if args.since else last_github_update()
        until = datetime.now(timezone.utc)
        commits = gitlab_commits(since, until)
    except urllib.error.HTTPError as error:
        sys.exit(f"HTTP error {error.code}: {error.url}")
    except urllib.error.URLError as error:
        sys.exit(f"Connection error: {error.reason}")

    with open(args.output, "w", encoding="utf-8") as file:
        file.write(render(commits, since, until))
    print(f"Saved {len(commits)} commits to {args.output}")


if __name__ == "__main__":
    main()
