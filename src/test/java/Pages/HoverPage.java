package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class HoverPage {
    Page page;
    private final Locator hover1;
    private final Locator text;

    public HoverPage(Page page){
        this.page = page;
        this.hover1 = page.locator("//img[@src='/img/avatar-blank.jpg']");
        this.text = page.locator(".example");
    }

    public void hoverCheck(){
        hover1.last().hover();
    }

    public String getText(){
        return text.innerText();
    }

}
