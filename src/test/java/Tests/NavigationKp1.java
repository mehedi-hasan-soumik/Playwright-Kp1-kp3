package Tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.microsoft.playwright.Page.NavigateOptions;
import com.microsoft.playwright.Page.WaitForURLOptions;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.Response;

import Base.BaseTest;
import Pages.HomePage;

public class NavigationKp1 extends BaseTest {

    @Test
    public void  navigationTest(){
        getPage().navigate("https://google.com");
        getPage().reload();
        getPage().goBack();
        getPage().goForward();
    }

    //kp2
    @Test
    public void waitForUrl(){
        getPage().navigate("https://google.com");
        getPage().waitForURL("https://www.google.com/");
        //custom time
        getPage().waitForURL("https://www.google.com/", new WaitForURLOptions().setTimeout(1000));
    }

    @Test
    public void setNavigationDefaultTimeout(){
        //if you want default time out so use it
        getPage().setDefaultTimeout(15000);
        getPage().navigate("https://google.com");

        //or custom time out
        getPage().navigate("https://www.google.com", new NavigateOptions().setTimeout(10000));
    }

    @Test
    public void handelErrors(){
        try {
            Response response = getPage().navigate("https://restful-booker.herokuapp.com/booking/1223" , new NavigateOptions().setTimeout(10000));

            if (response == null || response.status()>=400){
                throw new RuntimeException(
                    "Respones status:"+response.status()
                );
            }
        }
        catch (RuntimeException e){
            System.out.println("Exception Handel:"+e.getMessage());
        }
    }

    @Test
    public void retryRefreshNavigation(){
            String url = "https://google.com";
            int maxAttempts = 3;

            for (int a=1; a<=maxAttempts; a++){
                try {
                    Response response = getPage().navigate(url, new NavigateOptions().setTimeout(10000));
                    if (response.status() != 200){
                    throw new RuntimeException(
                        "Failed"+ response.status()
                    );
                    }
                    break;
                }
                catch (RuntimeException e) {
                    if (a==maxAttempts){
                        System.out.println("Handel it:"+e.getMessage());
                    }
                }
        }
    }
}
