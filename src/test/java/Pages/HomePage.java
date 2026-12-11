package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.ClickOptions;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.MouseButton;

public class HomePage {
    private Page page;
    private final Locator jsAlertLink;
    private final Locator hoverLink;

    public HomePage(Page page){
        this.page = page;
        this.jsAlertLink = page.locator("//a[@href='/javascript_alerts']");
        this.hoverLink = page.locator("//a[@href='/hovers']");
    }


    public Locator verifyPage(){
        return jsAlertLink;
    }

    public void clickJsAlertLink(){
        jsAlertLink.click();
        jsAlertLink.click(new ClickOptions().setButton(MouseButton.LEFT));
    }

    public void clickHoverLink(){
        hoverLink.click();
    }
}
