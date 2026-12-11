package Pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;

public class ElementAction {

    Page page;
    private final Locator drag1;
    private final Locator drag2;
    private final Locator dropDownList;
    private final Locator post;

    public ElementAction(Page page) {
        this.page = page;
        this.drag1 = page.locator("#column-a");
        this.drag2 = page.locator("#column-b");
        this.dropDownList = page.locator("#dropdown");
        this.post = page.locator(".jscroll-added");
    }

    public void dragAndDropCheck() {
        drag1.scrollIntoViewIfNeeded();
        drag1.dragTo(drag2);
    }

    public void checkDropDown(String value) {
        dropDownList.selectOption(value);
    }

    public void infinityScroll() {
        int previousCount = post.count();

        while (true) {

            post.last().scrollIntoViewIfNeeded();

            try {
                page.waitForFunction(
                    "previous => document.querySelectorAll('.jscroll-added').length > previous",
                    previousCount,
                    new Page.WaitForFunctionOptions().setTimeout(5000)
                );

                previousCount = post.count();

                System.out.println("Total content: " + previousCount);

            } catch (PlaywrightException e) {
                System.out.println("No more content loaded");
                break;
            }
        }
    }

    public void check(){
        for (int i = 1; i < 5; i++) {
            post.last().waitFor();
            post.last().scrollIntoViewIfNeeded();
        }
    }
}
