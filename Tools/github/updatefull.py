#!/usr/bin/env python3
"""List all commits from gitlab.com/single-player/rs2, from the first one until now.

Keep this file in the same folder as updatelast.py.

Usage:
    python updatefull.py
    python updatefull.py -o HISTORY.md
"""

import argparse
import sys
import urllib.error
from datetime import datetime, timezone

from updatelast import GITLAB_PROJECT, gitlab_commits, parse_date, render


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("-o", "--output", default="rs2_history.md", help="output file")
    args = parser.parse_args()

    until = datetime.now(timezone.utc)
    try:
        commits = gitlab_commits()
    except urllib.error.HTTPError as error:
        sys.exit(f"HTTP error {error.code}: {error.url}")
    except urllib.error.URLError as error:
        sys.exit(f"Connection error: {error.reason}")

    first = parse_date(commits[-1]["committed_date"]) if commits else until
    text = render(commits, first, until).split("\n", 1)[1]

    with open(args.output, "w", encoding="utf-8") as file:
        file.write(f"# Full commit history of {GITLAB_PROJECT}\n{text}")
    print(f"Saved {len(commits)} commits to {args.output}")


if __name__ == "__main__":
    main()
