package com.example.ui.views;

import com.example.model.InspectionChecklistItem;
import com.example.model.StatisticalDataPoint;
import com.example.service.SPCService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.charts.Chart;
import com.vaadin.flow.component.charts.model.*;
import com.vaadin.flow.component.charts.model.Label;
import com.vaadin.flow.component.charts.model.style.SolidColor;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

@Route("spc")
@PageTitle("SPC Charts | Quality Control")
@PermitAll
public class SPCDashboardView extends VerticalLayout {

    private final SPCService spcService;
    private final VerticalLayout chartContainer = new VerticalLayout();

    public SPCDashboardView(SPCService spcService) {
        this.spcService = spcService;

        H2 title = new H2("Statistical Process Control Charts");

        ComboBox<String> productCodeCombo = new ComboBox<>("Product Code");
        productCodeCombo.setItems(spcService.getProductCodes());

        ComboBox<String> itemNameCombo = new ComboBox<>("Measurement Item");
        itemNameCombo.setEnabled(false);

        productCodeCombo.addValueChangeListener(e -> {
            itemNameCombo.clear();
            if (e.getValue() != null) {
                List<InspectionChecklistItem> items = spcService.getChecklistItems(e.getValue());
                itemNameCombo.setItems(items.stream().map(InspectionChecklistItem::getItemName).distinct().sorted().toList());
                itemNameCombo.setEnabled(true);
            } else {
                itemNameCombo.setEnabled(false);
            }
        });

        Button generateBtn = new Button("Generate Chart", e -> {
            if (productCodeCombo.getValue() != null && itemNameCombo.getValue() != null) {
                generateChart(productCodeCombo.getValue(), itemNameCombo.getValue());
            }
        });
        generateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout controls = new HorizontalLayout(productCodeCombo, itemNameCombo, generateBtn);
        controls.setAlignItems(Alignment.END);

        chartContainer.setPadding(false);

        add(title, controls, chartContainer);
        setSizeFull();
        setPadding(true);
    }

    private void generateChart(String productCode, String itemName) {
        chartContainer.removeAll();

        List<StatisticalDataPoint> points = spcService.findDataPoints(productCode, itemName);

        if (points.isEmpty()) {
            chartContainer.add(new Paragraph("No data points found for the selected parameters."));
            return;
        }

        double mean = spcService.calculateMean(points);
        double stdDev = spcService.calculateStdDev(points);
        double ucl = mean + 3 * stdDev;
        double lcl = mean - 3 * stdDev;

        Chart chart = new Chart(ChartType.LINE);
        chart.setWidth("100%");
        chart.setHeight("400px");

        Configuration conf = chart.getConfiguration();
        conf.setTitle(new Title("SPC Chart - " + itemName + " (" + productCode + ")"));

        XAxis xAxis = conf.getxAxis();
        xAxis.setTitle(new AxisTitle("Measurement #"));

        YAxis yAxis = conf.getyAxis();
        yAxis.setTitle(new AxisTitle("Value"));

        // UCL line
        PlotLine uclLine = new PlotLine();
        uclLine.setValue(ucl);
        uclLine.setColor(new SolidColor("#FF0000"));
        uclLine.setDashStyle(DashStyle.DASH);
        uclLine.setWidth(2);
        uclLine.setLabel(new Label());
        uclLine.getLabel().setText("UCL: " + String.format("%.3f", ucl));

        // LCL line
        PlotLine lclLine = new PlotLine();
        lclLine.setValue(lcl);
        lclLine.setColor(new SolidColor("#FF0000"));
        lclLine.setDashStyle(DashStyle.DASH);
        lclLine.setWidth(2);
        lclLine.setLabel(new Label());
        lclLine.getLabel().setText("LCL: " + String.format("%.3f", lcl));

        // Mean line
        PlotLine meanLine = new PlotLine();
        meanLine.setValue(mean);
        meanLine.setColor(new SolidColor("#00AA00"));
        meanLine.setDashStyle(DashStyle.SOLID);
        meanLine.setWidth(2);
        meanLine.setLabel(new Label());
        meanLine.getLabel().setText("Mean: " + String.format("%.3f", mean));

        yAxis.setPlotLines(uclLine, lclLine, meanLine);

        ListSeries dataSeries = new ListSeries("Measurements");
        for (StatisticalDataPoint dp : points) {
            dataSeries.addData(dp.getMeasurementValue());
        }

        PlotOptionsLine plotOptions = new PlotOptionsLine();
        plotOptions.setMarker(new Marker(true));
        dataSeries.setPlotOptions(plotOptions);

        conf.addSeries(dataSeries);

        // Stats summary
        Paragraph stats = new Paragraph(
                "Points: " + points.size() +
                " | Mean: " + String.format("%.4f", mean) +
                " | Std Dev: " + String.format("%.4f", stdDev) +
                " | UCL: " + String.format("%.4f", ucl) +
                " | LCL: " + String.format("%.4f", lcl)
        );

        chartContainer.add(chart, stats);
    }
}
