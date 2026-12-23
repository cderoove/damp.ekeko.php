package damp.ekeko.php.plugin;

import org.eclipse.php.core.ast.nodes.ASTNode;
import org.eclipse.php.core.ast.nodes.ClassInstanceCreation;
import org.eclipse.php.core.ast.visitor.AbstractVisitor;

import com.google.common.collect.Multimap;

public class PHPTableAddingVisitor extends AbstractVisitor {
	
	Multimap<java.lang.Class<? extends ASTNode>, ASTNode> nodesPerType;
	
	public PHPTableAddingVisitor(Multimap<java.lang.Class<? extends ASTNode>, ASTNode> nodesPerType) {
		this.nodesPerType = nodesPerType;
	}
	
	@Override
	public void preVisit(ASTNode node) {
		super.preVisit(node);
		add(node);
		//PDT visits the children of this declaration, but not the declaration itself
		if(node instanceof ClassInstanceCreation) {
			ASTNode declaration = ((ClassInstanceCreation) node).getAnonymousClassDeclaration();
			if(declaration != null)
				add(declaration);
		}
	}
	
	private void add(ASTNode node) {
		nodesPerType.put(node.getClass(), node);
	}

}
