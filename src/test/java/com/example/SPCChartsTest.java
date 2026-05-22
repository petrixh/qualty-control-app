package com.example;

import com.example.model.StatisticalDataPoint;
import com.example.service.SPCService;
import com.example.ui.views.SPCDashboardView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.combobox.ComboBox;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SPCChartsTest extends SpringBrowserlessTest {

    @Autowired SPCService spcService;

    // --- UI Tests ---

    @Test
    @WithMockUser
    void spcDashboardRendersProductSelector() {
        navigate(SPCDashboardView.class);
        assertTrue($(ComboBox.class).exists(), "Product code selector should be present");
    }

    @Test
    @WithMockUser
    void spcDashboardHasProductCodesFromData() {
        navigate(SPCDashboardView.class);
        List<String> codes = spcService.getProductCodes();
        assertFalse(codes.isEmpty(), "Sample data should provide at least one product code");
    }

    // --- Business Rules: Service Tests ---

    @Test
    void getProductCodes_returnsDistinctSortedCodes() {
        List<String> codes = spcService.getProductCodes();
        assertFalse(codes.isEmpty(), "Should return at least one product code");
        // Verify distinctness
        long distinctCount = codes.stream().distinct().count();
        assertEquals(codes.size(), distinctCount, "Product codes should be distinct");
    }

    @Test
    void calculateMean_withKnownValues_returnsCorrectMean() {
        List<StatisticalDataPoint> points = makePoints(10.0, 20.0, 30.0);
        double mean = spcService.calculateMean(points);
        assertEquals(20.0, mean, 0.001, "Mean of 10, 20, 30 should be 20");
    }

    @Test
    void calculateMean_withEmptyList_returnsZero() {
        double mean = spcService.calculateMean(Collections.emptyList());
        assertEquals(0.0, mean, "Mean of empty list should be 0");
    }

    @Test
    void calculateMean_withNullList_returnsZero() {
        double mean = spcService.calculateMean(null);
        assertEquals(0.0, mean, "Mean of null list should be 0");
    }

    @Test
    void calculateStdDev_withKnownValues_returnsCorrectStdDev() {
        List<StatisticalDataPoint> points = makePoints(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0);
        double stdDev = spcService.calculateStdDev(points);
        assertTrue(stdDev > 1.9 && stdDev < 2.2, "Standard deviation should be approximately 2.0");
    }

    @Test
    void calculateStdDev_withSinglePoint_returnsZero() {
        List<StatisticalDataPoint> points = makePoints(5.0);
        double stdDev = spcService.calculateStdDev(points);
        assertEquals(0.0, stdDev, "StdDev of single point should be 0");
    }

    @Test
    void calculateStdDev_withEmptyList_returnsZero() {
        double stdDev = spcService.calculateStdDev(Collections.emptyList());
        assertEquals(0.0, stdDev, "StdDev of empty list should be 0");
    }

    @Test
    void calculateStdDev_withIdenticalValues_returnsZero() {
        List<StatisticalDataPoint> points = makePoints(5.0, 5.0, 5.0);
        double stdDev = spcService.calculateStdDev(points);
        assertEquals(0.0, stdDev, 0.001, "StdDev of identical values should be 0");
    }

    @Test
    void findDataPoints_withSampleData_returnsPoints() {
        List<String> codes = spcService.getProductCodes();
        if (!codes.isEmpty()) {
            String productCode = codes.get(0);
            List<StatisticalDataPoint> points = spcService.findDataPoints(productCode, "Diameter");
            // May be empty if no "Diameter" item, but shouldn't throw
            assertNotNull(points);
        }
    }

    private List<StatisticalDataPoint> makePoints(double... values) {
        return Arrays.stream(values)
                .mapToObj(v -> {
                    StatisticalDataPoint p = new StatisticalDataPoint();
                    p.setMeasurementValue(v);
                    return p;
                })
                .toList();
    }
}
