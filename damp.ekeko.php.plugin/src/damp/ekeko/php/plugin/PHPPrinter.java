package damp.ekeko.php.plugin;

import java.util.Iterator;

import org.eclipse.php.core.ast.nodes.ASTNode;
import org.eclipse.php.core.ast.nodes.ClassDeclaration;
import org.eclipse.php.core.ast.nodes.Identifier;
import org.eclipse.php.core.ast.nodes.StructuralPropertyDescriptor;
import org.eclipse.php.internal.core.ast.rewrite.ASTRewriteFlattener;

/**
 * Prints PHP nodes as source code.
 */
@SuppressWarnings("restriction")
class PHPPrinter extends ASTRewriteFlattener {

	PHPPrinter() {
		super(null);
	}

	static String print(ASTNode node) {
		PHPPrinter printer = new PHPPrinter();
		node.accept(printer);
		return printer.getResult();
	}

	/**
	 * The inherited method only knows the children of nodes that are being
	 * rewritten, which leaves all blocks empty.
	 */
	@Override
	protected Object getAttribute(ASTNode parent, StructuralPropertyDescriptor property) {
		return parent.getStructuralProperty(property);
	}

	/**
	 * The inherited method (as of PDT 8.4) throws an exception for classes
	 * that do not implement an interface, and omits the interfaces of others.
	 */
	@Override
	public boolean visit(ClassDeclaration declaration) {
		int modifier = declaration.getModifier();
		if(modifier != ClassDeclaration.MODIFIER_NONE)
			result.append(ClassDeclaration.getModifier(modifier)).append(' ');
		result.append("class ");
		if(declaration.getName() != null)
			declaration.getName().accept(this);
		if(declaration.getSuperClass() != null) {
			result.append(" extends ");
			declaration.getSuperClass().accept(this);
		}
		String separator = " implements ";
		for(Iterator<Identifier> i = declaration.interfaces().iterator(); i.hasNext(); separator = ", ") {
			result.append(separator);
			i.next().accept(this);
		}
		if(declaration.getBody() != null)
			declaration.getBody().accept(this);
		return false;
	}

}
