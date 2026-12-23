package test.damp.ekeko.php;

import org.eclipse.dltk.internal.core.ModelManager;
import org.junit.BeforeClass;
import org.junit.Test;
import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

import test.damp.EkekoTestHelper;

public class EkekoPHPTest {

	private static final Bundle myBundle = FrameworkUtil.getBundle(EkekoPHPTest.class);

	@BeforeClass
	public static void ensureTestCasesExist() throws Exception {
		EkekoTestHelper.ensureProjectImported(myBundle, "/resources/", "TestCase-PHP");
		//bindings are resolved through the index
		ModelManager.getModelManager().getIndexManager().waitUntilReady();
	}

	@Test
	public void testEkekoPHPSuite() {
		//from the bundle of Ekeko, as in its REPL
		Bundle ekekoBundle = FrameworkUtil.getBundle(EkekoTestHelper.class);
		EkekoTestHelper.testClojureNamespace(ekekoBundle, "test.damp.ekeko.php.php");
	}

}
