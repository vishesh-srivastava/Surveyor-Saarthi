import json, math, pathlib, re, unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
DATA = json.loads((ROOT / "app/src/main/assets/noida.geojson").read_text())
JAVA = (ROOT / "app/src/main/java/com/vishesh/noidamap/MainActivity.java").read_text()
MANIFEST = (ROOT / "app/src/main/AndroidManifest.xml").read_text()
GRADLE = (ROOT / "app/build.gradle").read_text()
FEATURES = DATA["features"]

class OfflineMapQualityTests(unittest.TestCase):
    pass

def add(name, fn):
    setattr(OfflineMapQualityTests, "test_" + name, lambda self: fn())

checks = [
("geojson_feature_collection", lambda: (_ for _ in ()).throw(AssertionError()) if DATA.get("type") != "FeatureCollection" else None),
("dataset_not_empty", lambda: (_ for _ in ()).throw(AssertionError()) if len(FEATURES) == 0 else None),
("minimum_sector_coverage", lambda: (_ for _ in ()).throw(AssertionError()) if len(FEATURES) < 100 else None),
("sector_number_field_present", lambda: (_ for _ in ()).throw(AssertionError()) if not all("sectornumber" in f.get("properties", {}) for f in FEATURES) else None),
("sector_numbers_nonblank", lambda: (_ for _ in ()).throw(AssertionError()) if not all(str(f["properties"]["sectornumber"]).strip() for f in FEATURES) else None),
("feature_ids_unique", lambda: (_ for _ in ()).throw(AssertionError()) if len({f.get("id") for f in FEATURES}) != len(FEATURES) else None),
("sector_names_unique", lambda: (_ for _ in ()).throw(AssertionError()) if len({str(f["properties"]["sectornumber"]).upper() for f in FEATURES}) != len(FEATURES) else None),
("all_geometries_present", lambda: (_ for _ in ()).throw(AssertionError()) if not all(f.get("geometry") for f in FEATURES) else None),
("all_geometries_polygon", lambda: (_ for _ in ()).throw(AssertionError()) if not all(f["geometry"]["type"] == "Polygon" for f in FEATURES) else None),
("all_coordinate_arrays_present", lambda: (_ for _ in ()).throw(AssertionError()) if not all(f["geometry"].get("coordinates") for f in FEATURES) else None),
("all_rings_have_vertices", lambda: (_ for _ in ()).throw(AssertionError()) if not all(len(f["geometry"]["coordinates"][0]) >= 4 for f in FEATURES) else None),
("all_rings_closed", lambda: (_ for _ in ()).throw(AssertionError()) if not all(f["geometry"]["coordinates"][0][0] == f["geometry"]["coordinates"][0][-1] for f in FEATURES) else None),
("longitude_bounds_valid", lambda: (_ for _ in ()).throw(AssertionError()) if not all(76.0 <= p[0] <= 79.0 for f in FEATURES for ring in f["geometry"]["coordinates"] for p in ring) else None),
("latitude_bounds_valid", lambda: (_ for _ in ()).throw(AssertionError()) if not all(27.0 <= p[1] <= 30.0 for f in FEATURES for ring in f["geometry"]["coordinates"] for p in ring) else None),
("coordinates_finite", lambda: (_ for _ in ()).throw(AssertionError()) if not all(math.isfinite(v) for f in FEATURES for ring in f["geometry"]["coordinates"] for p in ring for v in p[:2]) else None),
("coordinates_are_pairs", lambda: (_ for _ in ()).throw(AssertionError()) if not all(len(p) >= 2 for f in FEATURES for ring in f["geometry"]["coordinates"] for p in ring) else None),
("area_values_positive", lambda: (_ for _ in ()).throw(AssertionError()) if not all(float(f["properties"]["st_area(shape)"]) > 0 for f in FEATURES) else None),
("perimeter_values_positive", lambda: (_ for _ in ()).throw(AssertionError()) if not all(float(f["properties"]["st_perimeter(shape)"]) > 0 for f in FEATURES) else None),
("sector_search_is_case_insensitive", lambda: (_ for _ in ()).throw(AssertionError()) if "toLowerCase(Locale.ROOT)" not in JAVA else None),
("labels_default_off", lambda: (_ for _ in ()).throw(AssertionError()) if "labels.setChecked(false)" not in JAVA else None),
("label_toggle_wired", lambda: (_ for _ in ()).throw(AssertionError()) if "map.showLabels=checked" not in JAVA else None),
("map_selection_updates_details", lambda: (_ for _ in ()).throw(AssertionError()) if "showSector(s)" not in JAVA else None),
("map_tap_hit_testing_present", lambda: (_ for _ in ()).throw(AssertionError()) if ".region.contains(" not in JAVA else None),
("pan_gesture_present", lambda: (_ for _ in ()).throw(AssertionError()) if "ACTION_MOVE" not in JAVA else None),
("pinch_zoom_present", lambda: (_ for _ in ()).throw(AssertionError()) if "ScaleGestureDetector" not in JAVA else None),
("zoom_has_lower_bound", lambda: (_ for _ in ()).throw(AssertionError()) if "Math.max(1" not in JAVA else None),
("zoom_has_upper_bound", lambda: (_ for _ in ()).throw(AssertionError()) if "Math.min(12" not in JAVA else None),
("search_input_present", lambda: (_ for _ in ()).throw(AssertionError()) if "Search a sector" not in JAVA else None),
("search_ime_handler_present", lambda: (_ for _ in ()).throw(AssertionError()) if "setOnEditorActionListener" not in JAVA else None),
("search_focus_present", lambda: (_ for _ in ()).throw(AssertionError()) if "void focus(Sector s)" not in JAVA else None),
("offline_asset_loading_present", lambda: (_ for _ in ()).throw(AssertionError()) if 'getAssets().open("noida.geojson")' not in JAVA else None),
("background_asset_loading_present", lambda: (_ for _ in ()).throw(AssertionError()) if "new Thread(" not in JAVA else None),
("load_error_state_present", lambda: (_ for _ in ()).throw(AssertionError()) if "Map data unavailable" not in JAVA else None),
("feature_sorting_present", lambda: (_ for _ in ()).throw(AssertionError()) if "Collections.sort(sectors" not in JAVA else None),
("polygon_path_closed", lambda: (_ for _ in ()).throw(AssertionError()) if "s.path.close()" not in JAVA else None),
("polygon_region_built", lambda: (_ for _ in ()).throw(AssertionError()) if "s.region.setPath" not in JAVA else None),
("selected_sector_styled", lambda: (_ for _ in ()).throw(AssertionError()) if "s==selected" not in JAVA else None),
("empty_query_supported", lambda: (_ for _ in ()).throw(AssertionError()) if 'query.isEmpty()' not in JAVA else None),
("no_network_permission", lambda: (_ for _ in ()).throw(AssertionError()) if "INTERNET" in MANIFEST else None),
("launcher_activity_exported", lambda: (_ for _ in ()).throw(AssertionError()) if 'android:exported="true"' not in MANIFEST else None),
("min_sdk_supported", lambda: (_ for _ in ()).throw(AssertionError()) if "minSdk 23" not in GRADLE else None),
("target_sdk_configured", lambda: (_ for _ in ()).throw(AssertionError()) if "targetSdk" not in GRADLE else None),
("java_17_configured", lambda: (_ for _ in ()).throw(AssertionError()) if "VERSION_17" not in GRADLE else None),
("application_id_present", lambda: (_ for _ in ()).throw(AssertionError()) if "applicationId" not in GRADLE else None),
("backup_disabled", lambda: (_ for _ in ()).throw(AssertionError()) if 'android:allowBackup="false"' not in MANIFEST else None),
("portrait_lock_present", lambda: (_ for _ in ()).throw(AssertionError()) if 'screenOrientation="portrait"' not in MANIFEST else None),
("status_bar_insets_handled", lambda: (_ for _ in ()).throw(AssertionError()) if "getSystemWindowInsetTop()" not in JAVA else None),
("navigation_bar_insets_handled", lambda: (_ for _ in ()).throw(AssertionError()) if "getSystemWindowInsetBottom()" not in JAVA else None),
("tap_accessibility_click_present", lambda: (_ for _ in ()).throw(AssertionError()) if "performClick()" not in JAVA else None),
("map_count_indicator_present", lambda: (_ for _ in ()).throw(AssertionError()) if "mapped areas" not in JAVA else None),
("selection_name_rendered", lambda: (_ for _ in ()).throw(AssertionError()) if '"Sector " + s.name' not in JAVA else None),
]
assert len(checks) == 50, len(checks)
for name, fn in checks: add(name, fn)

if __name__ == "__main__":
    suite = unittest.defaultTestLoader.loadTestsFromTestCase(OfflineMapQualityTests)
    result = unittest.TextTestRunner(verbosity=2).run(suite)
    raise SystemExit(0 if result.wasSuccessful() else 1)
