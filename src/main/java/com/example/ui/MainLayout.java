package com.example.ui;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.Layout;
import jakarta.annotation.security.PermitAll;

@Layout
@PermitAll
public class MainLayout extends AppLayout {

    public MainLayout() {
        setPrimarySection(Section.DRAWER);
        addToNavbar(new DrawerToggle());

        H1 appName = new H1("Quality Control");
        appName.getStyle()
                .set("font-size", "var(--aura-font-size-m)")
                .set("font-weight", "var(--aura-font-weight-semibold)")
                .set("margin", "var(--vaadin-padding-m)");
        addToDrawer(appName);

        SideNav nav = new SideNav();
        nav.getStyle().set("padding", "var(--vaadin-padding-s)");

        nav.addItem(new SideNavItem("Inspections", "/inspection", VaadinIcon.CLIPBOARD_CHECK.create()));
        nav.addItem(new SideNavItem("Defects", "/defects", VaadinIcon.WARNING.create()));
        nav.addItem(new SideNavItem("Batches", "/batches", VaadinIcon.CUBES.create()));
        nav.addItem(new SideNavItem("Non-Conformance Reports", "/ncr", VaadinIcon.FILE_TEXT.create()));
        nav.addItem(new SideNavItem("Corrective Actions", "/corrective-actions", VaadinIcon.TOOLS.create()));
        nav.addItem(new SideNavItem("SPC Charts", "/spc", VaadinIcon.CHART.create()));
        nav.addItem(new SideNavItem("Certificates of Analysis", "/certificates", VaadinIcon.MEDAL.create()));

        Scroller scroller = new Scroller(nav);
        addToDrawer(scroller);
    }
}
