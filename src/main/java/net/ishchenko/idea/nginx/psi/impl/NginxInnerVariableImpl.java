package net.ishchenko.idea.nginx.psi.impl;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.document.util.TextRange;
import consulo.language.ast.ASTNode;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiElementVisitor;
import consulo.language.psi.PsiReference;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.language.util.IncorrectOperationException;
import jakarta.annotation.Nonnull;
import net.ishchenko.idea.nginx.annotator.NginxElementVisitor;
import net.ishchenko.idea.nginx.psi.NginxContext;
import net.ishchenko.idea.nginx.psi.NginxInnerVariable;
import net.ishchenko.idea.nginx.psi.NginxVariableReference;

import java.util.Collection;

/**
 * @author Max
 * @since 2009-08-14
 */
public class NginxInnerVariableImpl extends NginxElementImpl implements NginxInnerVariable {
    public NginxInnerVariableImpl(@Nonnull ASTNode node) {
        super(node);
    }

    @Override
    public void accept(@Nonnull PsiElementVisitor visitor) {
        if (visitor instanceof NginxElementVisitor nginxElementVisitor) {
            nginxElementVisitor.visitInnerVariable(this);
        }
        else {
            visitor.visitElement(this);
        }
    }

    @Override
    @RequiredReadAction
    public String getName() {
        return getText().substring(1);
    }

    @Override
    @RequiredWriteAction
    public PsiElement setName(String name) throws IncorrectOperationException {
        throw new IncorrectOperationException();
    }

    @Override
    @RequiredReadAction
    public PsiReference getReference() {
        PsiReference[] references = getReferences();
        return references.length == 0 ? null : references[0];
    }

    @Nonnull
    @Override
    @RequiredReadAction
    public PsiReference[] getReferences() {
        Collection<NginxInnerVariable> children = PsiTreeUtil.findChildrenOfType(
            PsiTreeUtil.findFirstParent(this, elem -> elem instanceof NginxContext),
            NginxInnerVariable.class
        );
        return children.stream()
            .filter(child -> child.getName().contains(this.getName()))
            .map(child -> new NginxVariableReference(this, new TextRange(0, child.getName().length() + 1)))
            .toArray(PsiReference[]::new);
    }
}
