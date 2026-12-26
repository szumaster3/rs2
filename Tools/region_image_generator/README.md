# Map image generator

Python tool for rendering RuneScape terrain maps and validating mapscapes, landscapes and XTEA keys.

## References

- [MapRenderer.kt](https://github.com/openrs2/openrs2/blob/master/archive/src/main/kotlin/org/openrs2/archive/map/MapRenderer.kt) -
  terrain rendering and region status overlays.
- [FluType.kt](https://github.com/openrs2/openrs2/blob/master/archive/src/main/kotlin/org/openrs2/archive/map/FluType.kt) -
  underlay definitions.
- [FloType.kt](https://github.com/openrs2/openrs2/blob/master/archive/src/main/kotlin/org/openrs2/archive/map/FloType.kt) -
  overlay definitions.
- [Colors.kt](https://github.com/openrs2/openrs2/blob/master/archive/src/main/kotlin/org/openrs2/archive/map/Colors.kt) -
  HSL colour conversion and texture brightness.

## Requirements

- Python 3.8+
- Pillow (required only for PNG rendering).
- A JS5 cache directory or ZIP archive and an `xteas.json` file (RS2 or OpenRS2 format).

Install Pillow:

```bash
python -m pip install pillow
```

## Usage

Set the cache and XTEA paths in `config.json` (located next to the script):

```json
{
  "cache": "../../Server/data/cache/",
  "xteas": "../../Server/data/configs/xteas.json"
}
```

Paths may be absolute or relative to the configuration file. Use forward slashes for Windows paths (
e.g. `C:/RS2/cache`). The cache path may also point to a ZIP archive.

Once `config.json` is configured, simply run the script without any additional arguments:

```bash
python draw.py
```

Run validation only using the configured paths:

```bash
python draw.py --audit-only
```

Use an alternative configuration file:

```bash
python draw.py --config path/to/config.json
```

### Manual usage

Explicit positional arguments override the paths defined in `config.json`.

Generate a map from a local cache directory:

```bash
python draw.py cache xteas.json
```

Alternatively, use a ZIP archive:

```bash
python draw.py cache.zip xteas.json
```

Run validation only (without generating a PNG):

```bash
python draw.py cache xteas.json --audit-only
```

### Custom output

Specify custom output filenames:

```bash
python draw.py --output custom_name.png --csv custom_name.csv
```

Alternatively, provide explicit cache and XTEA paths:

```bash
python draw.py cache xteas.json --output custom_name.png --csv custom_name.csv
```

By default, generated files are written to the `output/` directory. If you pass only a filename, it will also be created
inside `output/`. If you pass a full or nested path, that path is used as-is.

## Output

- `output/map.png` - terrain map with region coordinates. Green borders indicate readable regions; red indicates a
  mapscape or landscape read failure.
- `output/region-audit.csv` - region IDs, group IDs, XTEA status, validation results, object counts and error details.
  Sorted by region ID, with readable column headers, semicolon-separated values and UTF-8 BOM for Excel.

## Help

Use the following command to display all available options:

```bash
python draw.py --help
```