package Tests;


import org.testng.Assert;
import org.testng.annotations.Test;
import Base.BaseTest;
import Pages.HoverPage;
import Pages.TabHandel;

public class NewTabCheck extends BaseTest {

    @Test
    public void NewTabCheck(){
        getPage().navigate("https://the-internet.herokuapp.com/windows");
        TabHandel tabHandel = new TabHandel(getPage());
        HoverPage  hoverPage = tabHandel.clickHere();
        Assert.assertEquals(hoverPage.getText(),"New Window");
    }
}
