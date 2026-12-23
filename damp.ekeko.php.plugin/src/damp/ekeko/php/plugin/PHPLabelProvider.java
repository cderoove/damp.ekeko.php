package damp.ekeko.php.plugin;

import java.util.List;

import org.eclipse.php.core.ast.nodes.ASTNode;
import org.eclipse.swt.graphics.Image;

import baristaui.views.queryResult.SOULLabelProvider;

/**
 * Labels PHP nodes in query results, and leaves everything else (e.g., Java
 * nodes) to the label provider of Ekeko itself.
 */
public class PHPLabelProvider extends SOULLabelProvider {

	public static String asString(ASTNode node) {
		return PHPPrinter.print(node);
	}

	//query results are shown in tables, of which the rows are a single line high
	private static String asLine(ASTNode node) {
		return asString(node).replaceAll("\\s+", " ").trim();
	}

	@Override 
	public Image getImage(Object object) {
		if(object instanceof ASTNode) {
			return null;
		} else {
			return super.getImage(object);
		}
	}

	@Override
	public String prettyPrint(Object element) {
		//ASTNode.toString() prints an XML representation, also when called through List.toString()
		if(element instanceof ASTNode) {
			return asLine((ASTNode) element);
		} 
		if(element != null && isEkekoWrapperForValue(element)) {
			Object value = getWrappedValue(element);
			if(value instanceof List && ((List<?>) value).stream().allMatch(ASTNode.class::isInstance)) {
				return ((List<?>) value).stream().map(node -> asLine((ASTNode) node)).toList().toString();
			}
		}
		return super.prettyPrint(element);
	}
}
