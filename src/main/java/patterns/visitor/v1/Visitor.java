package patterns.visitor.v1;

import patterns.visitor.v1.objects.Circle;
import patterns.visitor.v1.objects.CompoundGraphic;
import patterns.visitor.v1.objects.Dot;
import patterns.visitor.v1.objects.Shape;

public interface Visitor {

	void visit(Shape shape);
	void visit(Dot dot);
	void visit(Circle circle);
//	void visit(Rectangle rectangle);
	void visit(CompoundGraphic compound);

//	void visit(Graphic graphic);

}
