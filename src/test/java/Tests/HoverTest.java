package Tests;

import org.testng.annotations.Test;

import com.microsoft.playwright.BrowserContext;

import Base.BaseTest;
import Pages.HomePage;
import Pages.HoverPage;

public class HoverTest  extends BaseTest {

    @Test
    public void testHover(){
        HomePage homePage = new HomePage(getPage());
        homePage.clickHoverLink();
        HoverPage hoverPage = new HoverPage(getPage());
        hoverPage.hoverCheck();
    }
}
