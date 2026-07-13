package com.kemper.insurance;

import org.junit.Test;

public class KemperInsuranceAppTest {

    @Test
    public void main_CompletesForLegacyWarApplication() {
        KemperInsuranceApp.main(new String[0]);
    }

    @Test
    public void constructor_CreatesApplicationMarker() {
        new KemperInsuranceApp();
    }
}
