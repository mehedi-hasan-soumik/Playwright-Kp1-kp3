package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class TabHandel {
    Page page;
    private final Locator clickHere;



    public TabHandel(Page page) {
        this.page = page;
        this.clickHere =page.locator("//a[@href='/windows/new']");

    }

    public HoverPage clickHere() {
        Page newTab = page.waitForPopup(
            ()->{clickHere.click();}
        );
        return new HoverPage(newTab);
    }
}
