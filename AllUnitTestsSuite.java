package Final;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        LoginUnitTest.class,
        ShipmentAddingUnitTest.class
})
public class AllUnitTestsSuite {

}