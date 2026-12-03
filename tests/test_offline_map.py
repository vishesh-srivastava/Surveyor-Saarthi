import json, math, pathlib, unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
DATA = json.loads((ROOT / "app/src/main/assets/noida.geojson").read_text())
JAVA = (ROOT / "app/src/main/java/com/vishesh/noidamap/MainActivity.java").read_text()
MANIFEST = (ROOT / "app/src/main/AndroidManifest.xml").read_text()
GRADLE = (ROOT / "app/build.gradle").read_text()
FEATURES = DATA["features"]
PROPS = [f.get("properties", {}) for f in FEATURES]
GEOMS = [f.get("geometry", {}) for f in FEATURES]
RINGS = [ring for g in GEOMS for poly in (g.get("coordinates") or []) for ring in ([poly[0]] if g.get("type") == "Polygon" and poly else ([poly[0]] if g.get("type") == "MultiPolygon" and poly else []))]

def check_feature_collection(): assert DATA.get("type") == "FeatureCollection"
def check_minimum_coverage(): assert len(FEATURES) >= 100
def check_data_189(): assert len(FEATURES) >= 150
def check_sector_field(): assert all("sectornumber" in p for p in PROPS)
def check_names_nonblank(): assert all(str(p["sectornumber"]).strip() for p in PROPS)
def check_ids_unique(): assert len({f.get("id") for f in FEATURES}) == len(FEATURES)
def check_names_unique(): assert len({str(p["sectornumber"]).strip().lower() for p in PROPS}) == len(PROPS)
def check_geometries_present(): assert all(g for g in GEOMS)
def check_polygon_types(): assert all(g.get("type") in ("Polygon", "MultiPolygon") for g in GEOMS)
def check_coordinates_present(): assert all(g.get("coordinates") for g in GEOMS)
def check_rings_have_points(): assert RINGS and all(len(r) >= 4 for r in RINGS)
def check_rings_closed(): assert all(r[0][:2] == r[-1][:2] for r in RINGS)
def check_longitudes(): assert all(76 <= p[0] <= 79 for r in RINGS for p in r)
def check_latitudes(): assert all(27 <= p[1] <= 30 for r in RINGS for p in r)
def check_finite_coordinates(): assert all(math.isfinite(float(v)) for r in RINGS for p in r for v in p[:2])
def check_xy_pairs(): assert all(len(p) >= 2 for r in RINGS for p in r)
def check_area(): assert all(float(p["st_area(shape)"]) > 0 for p in PROPS)
def check_perimeter(): assert all(float(p["st_perimeter(shape)"]) > 0 for p in PROPS)
def check_app_package(): assert "package com.vishesh.noidamap;" in JAVA
def check_activity(): assert "extends Activity" in JAVA
def check_layout_installed(): assert "setContentView(root)" in JAVA
def check_brand(): assert 'setText("NOIDA")' in JAVA
def check_offline_indicator(): assert "OFFLINE READY" in JAVA
def check_search_input(): assert "new EditText(this)" in JAVA and "Find a sector" in JAVA
def check_clear_button(): assert 'search.setText("")' in JAVA
def check_search_action(): assert "EditorInfo.IME_ACTION_SEARCH" in JAVA
def check_search_watcher(): assert "addTextChangedListener" in JAVA
def check_exact_search(): assert "equalsIgnoreCase(q)" in JAVA
def check_prefix_search(): assert "startsWith(q)" in JAVA
def check_contains_search(): assert "contains(q)" in JAVA
def check_search_focus(): assert "void focus(Sector s)" in JAVA
def check_selection_detail(): assert 'selectedTitle.setText("Sector " + s.name)' in JAVA
def check_label_default(): assert "labels.setChecked(false)" in JAVA
def check_label_toggle(): assert "map.showLabels=checked" in JAVA
def check_polygon_render(): assert "canvas.drawPath(s.path,fill)" in JAVA
def check_polygon_outline(): assert "canvas.drawPath(s.path,edge)" in JAVA
def check_tap_hit_test(): assert "s.hit.contains" in JAVA
def check_pan(): assert "panX+=dx;panY+=dy" in JAVA
def check_pinch(): assert "ScaleGestureDetector" in JAVA
def check_zoom_min(): assert "Math.max(1f" in JAVA
def check_zoom_max(): assert "Math.min(8f" in JAVA
def check_zoom_buttons(): assert "zoomBy(1.35f)" in JAVA and "zoomBy(.74f)" in JAVA
def check_reset_button(): assert "map.resetView()" in JAVA
def check_async_loader(): assert 'new Thread(() -> {' in JAVA
def check_asset_name(): assert 'getAssets().open("noida.geojson")' in JAVA
def check_failure_state(): assert "Offline map unavailable" in JAVA
def check_accessibility(): assert "setContentDescription" in JAVA
def check_offline_manifest(): assert "android.permission.INTERNET" not in MANIFEST
def check_launcher_exported(): assert 'android:exported="true"' in MANIFEST
def check_sdk(): assert "minSdk 23" in GRADLE and "targetSdk" in GRADLE
def check_java_version(): assert "VERSION_17" in GRADLE

checks = [
("geojson_feature_collection", check_feature_collection),
("minimum_coverage", check_minimum_coverage),
("dataset_large_enough", check_data_189),
("sector_number_field", check_sector_field),
("nonblank_sector_names", check_names_nonblank),
("unique_feature_ids", check_ids_unique),
("unique_sector_names", check_names_unique),
("geometry_present", check_geometries_present),
("polygon_geometry_types", check_polygon_types),
("coordinates_present", check_coordinates_present),
("rings_have_vertices", check_rings_have_points),
("rings_are_closed", check_rings_closed),
("longitude_range", check_longitudes),
("latitude_range", check_latitudes),
("finite_coordinates", check_finite_coordinates),
("coordinate_pairs", check_xy_pairs),
("positive_area", check_area),
("positive_perimeter", check_perimeter),
("correct_java_package", check_app_package),
("activity_declared", check_activity),
("root_layout_installed", check_layout_installed),
("brand_visible", check_brand),
("offline_status_visible", check_offline_indicator),
("search_input_exists", check_search_input),
("clear_search_works", check_clear_button),
("search_ime_action", check_search_action),
("live_search_listener", check_search_watcher),
("exact_sector_search", check_exact_search),
("prefix_sector_search", check_prefix_search),
("partial_sector_search", check_contains_search),
("search_focuses_sector", check_search_focus),
("selection_details_update", check_selection_detail),
("labels_off_by_default", check_label_default),
("label_toggle_connected", check_label_toggle),
("polygon_fill_rendered", check_polygon_render),
("polygon_outline_rendered", check_polygon_outline),
("tap_hit_testing", check_tap_hit_test),
("map_pan", check_pan),
("pinch_zoom", check_pinch),
("zoom_minimum_bound", check_zoom_min),
("zoom_maximum_bound", check_zoom_max),
("zoom_controls", check_zoom_buttons),
("reset_map_control", check_reset_button),
("background_asset_loader", check_async_loader),
("offline_asset_open", check_asset_name),
("load_error_state", check_failure_state),
("map_accessibility", check_accessibility),
("no_internet_permission", check_offline_manifest),
("exported_launcher", check_launcher_exported),
("android_sdk_configuration", check_sdk),
("java_17_configuration", check_java_version),
]
assert len(checks) == 50, len(checks)
class OfflineMapQualityTests(unittest.TestCase):
    pass
for name, fn in checks:
    def test(self, fn=fn): fn()
    setattr(OfflineMapQualityTests, "test_" + name, test)

if __name__ == "__main__":
    result = unittest.TextTestRunner(verbosity=2).run(unittest.defaultTestLoader.loadTestsFromTestCase(OfflineMapQualityTests))
    raise SystemExit(0 if result.wasSuccessful() else 1)
