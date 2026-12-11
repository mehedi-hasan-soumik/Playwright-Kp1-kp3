package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Locator.FilterOptions;
import com.microsoft.playwright.Page;

public class LocatorExample {

    Page page;
    private final Locator exam1;
    private final Locator exam2;

    public LocatorExample(Page page){
        this.page = page;
        this.exam1 = page.locator("locator//");
        this.exam2 = page.locator("locator//*");
    }

    public void locatorFirst(){
        exam1.first();
        //then any action
    }

    public void locatorNth(){
        exam1.nth(3);
        //then any action
    }

    public void locatorFilter(){
        exam1.filter( new FilterOptions().setHasText("text"));
    }

    public Locator dynamicLocator(String locatorText){
         return page.locator("nnn" + locatorText + "mmm");
    }
}
