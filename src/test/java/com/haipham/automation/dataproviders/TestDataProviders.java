package com.haipham.automation.dataproviders;

import com.haipham.automation.models.LoginData;
import com.haipham.automation.utils.JsonDataReader;
import org.testng.annotations.DataProvider;

import java.util.List;

/**
 * Central place for data-driven tests. Each provider reads a JSON file in src/test/resources/testdata.
 */
public final class TestDataProviders {

    private TestDataProviders() {
    }

    @DataProvider(name = "invalidLogins")
    public static Object[][] invalidLogins() {
        return toRows(JsonDataReader.readList("invalid-logins.json", LoginData.class));
    }

    @DataProvider(name = "searchKeywords")
    public static Object[][] searchKeywords() {
        return toRows(JsonDataReader.readList("search-keywords.json", String.class));
    }

    private static Object[][] toRows(List<?> items) {
        return items.stream().map(item -> new Object[]{item}).toArray(Object[][]::new);
    }
}
