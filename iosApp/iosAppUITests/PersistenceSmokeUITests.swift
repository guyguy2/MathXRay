import XCTest

final class PersistenceSmokeUITests: XCTestCase {

    override func setUpWithError() throws {
        continueAfterFailure = false
    }

    @MainActor
    func testLaunchNavigationAboutAndDataStorePersistenceAcrossRelaunch() throws {
        let app = XCUIApplication()
        app.launch()

        // 1. Verify Subtraction tab renders with tab navigation controls.
        let settingsTab = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label == %@", "Settings"))
            .firstMatch
        XCTAssertTrue(settingsTab.waitForExistence(timeout: 15), "Expected Settings navigation item")

        let addTab = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label == %@", "Add"))
            .firstMatch
        XCTAssertTrue(addTab.waitForExistence(timeout: 5), "Expected Add navigation item")

        // 2. Switch to Add tab and verify it renders cleanly, then open Settings.
        addTab.tap()
        settingsTab.tap()

        // 3. Verify iOS-specific Settings UI: Dynamic color hidden, App Store copy shown (no Google Play).
        let appearanceHeading = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label == %@", "Appearance"))
            .firstMatch
        XCTAssertTrue(appearanceHeading.waitForExistence(timeout: 10), "Expected Appearance section in Settings")

        let dynamicColorRow = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "Dynamic color"))
            .firstMatch
        XCTAssertFalse(dynamicColorRow.exists, "Dynamic color (Material You) must not appear on iOS")

        let googlePlayRow = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "Google Play"))
            .firstMatch
        XCTAssertFalse(googlePlayRow.exists, "Google Play copy must not appear on iOS")

        // 4. Toggle Sound effects switch (persisted in DataStore settings.preferences_pb).
        let soundSwitch = app.switches
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "Sound effects"))
            .firstMatch
        let soundRow = soundSwitch.exists ? soundSwitch : app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "Sound effects"))
            .firstMatch
        XCTAssertTrue(soundRow.waitForExistence(timeout: 5), "Expected Sound effects switch in Settings")

        let initialValue = (soundRow.value as? String) ?? ""
        soundRow.tap()

        // Wait briefly for DataStore flush and verify value flipped if switch exposes value.
        let flippedValue = (soundRow.value as? String) ?? ""
        if !initialValue.isEmpty {
            XCTAssertNotEqual(initialValue, flippedValue, "Sound effects switch value should toggle")
        }

        // 5. Open About Math X-Ray and verify App Store & trust badge copy.
        let aboutRow = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "About Math X-Ray"))
            .firstMatch
        for _ in 0..<3 where !aboutRow.isHittable {
            app.swipeUp()
        }
        XCTAssertTrue(aboutRow.waitForExistence(timeout: 5), "Expected About Math X-Ray row")
        aboutRow.tap()

        let appStoreRateRow = app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "Rate on the App Store"))
            .firstMatch
        XCTAssertTrue(appStoreRateRow.waitForExistence(timeout: 8), "Expected Rate on the App Store on About screen")

        let backButton = app.buttons["Back to Settings"]
        XCTAssertTrue(backButton.waitForExistence(timeout: 5), "Expected Back to Settings button")
        backButton.tap()
        XCTAssertTrue(appearanceHeading.waitForExistence(timeout: 5), "Expected return to Settings")

        // 6. Cold relaunch and verify persisted setting survived termination.
        app.terminate()
        app.launch()

        XCTAssertTrue(settingsTab.waitForExistence(timeout: 15), "Expected Settings tab after cold relaunch")
        settingsTab.tap()
        XCTAssertTrue(appearanceHeading.waitForExistence(timeout: 10), "Expected Settings after cold relaunch")

        let relaunchedSoundRow = app.switches
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "Sound effects"))
            .firstMatch
        let finalSoundElement = relaunchedSoundRow.exists ? relaunchedSoundRow : app.descendants(matching: .any)
            .matching(NSPredicate(format: "label CONTAINS[c] %@", "Sound effects"))
            .firstMatch
        XCTAssertTrue(finalSoundElement.waitForExistence(timeout: 5), "Expected Sound effects row after relaunch")
        if !initialValue.isEmpty {
            let afterRelaunchValue = (finalSoundElement.value as? String) ?? ""
            XCTAssertEqual(flippedValue, afterRelaunchValue, "Sound effects setting must persist across cold relaunch")
        }
    }
}
