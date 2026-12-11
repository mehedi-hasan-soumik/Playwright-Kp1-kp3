package Tests;

import org.testng.annotations.Test;


import Base.BaseTest;
import Pages.ElementAction;

public class DragAndDropTest extends BaseTest {

    @Test
    public void dragAndDropTest(){
        getPage().navigate("https://the-internet.herokuapp.com/drag_and_drop");
        ElementAction elementAction = new ElementAction(getPage());
        elementAction.dragAndDropCheck();
        getPage().evaluate("window.scrollTo(0, document.body.scrollHeight)");
        getPage().evaluate("window.scrollTo(0, 0)");
        getPage().evaluate("window.scrollBy(0, 500)");
    }

    @Test
    public void dropDownCheckTest(){
        getPage().navigate("https://the-internet.herokuapp.com/dropdown");
        ElementAction elementAction = new ElementAction(getPage());
        elementAction.checkDropDown("1");
    }

    @Test
    public void infinityTest(){
        getPage().navigate("https://the-internet.herokuapp.com/infinite_scroll");
        ElementAction elementAction = new ElementAction(getPage());
        elementAction.check();
    }
}
