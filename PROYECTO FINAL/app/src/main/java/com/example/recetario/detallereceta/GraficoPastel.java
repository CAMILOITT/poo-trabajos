package com.example.recetario.detallereceta;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.example.recetario.R;

// grafico de pastel de proteinas, carbohidratos y grasas (sin librerias)
public class GraficoPastel extends View {

    private float proteinas, carbohidratos, grasas; // en kcal
    private Paint pincel;

    // este constructor lo usa Android cuando el grafico esta en el xml
    public GraficoPastel(Context context, AttributeSet atributos) {
        super(context, atributos);
        pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    }

    // se llama desde la pantalla y vuelve a dibujar
    public void setValores(float proteinas, float carbohidratos, float grasas) {
        this.proteinas = proteinas;
        this.carbohidratos = carbohidratos;
        this.grasas = grasas;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas lienzo) {
        super.onDraw(lienzo);

        float total = proteinas + carbohidratos + grasas;
        RectF area = new RectF(0, 0, getWidth(), getHeight());

        // sin datos se dibuja un circulo gris
        if (total <= 0)
        {
            pincel.setColor(getContext().getColor(R.color.borde));
            lienzo.drawOval(area, pincel);
            return;
        }

        // cada parte ocupa su porcentaje de los 360 grados
        float inicio = -90; // empieza arriba
        float anguloProteinas = proteinas / total * 360;
        float anguloCarbohidratos = carbohidratos / total * 360;
        float anguloGrasas = grasas / total * 360;

        pincel.setColor(getContext().getColor(R.color.grafico_proteinas));
        lienzo.drawArc(area, inicio, anguloProteinas, true, pincel);
        inicio = inicio + anguloProteinas;

        pincel.setColor(getContext().getColor(R.color.grafico_carbohidratos));
        lienzo.drawArc(area, inicio, anguloCarbohidratos, true, pincel);
        inicio = inicio + anguloCarbohidratos;

        pincel.setColor(getContext().getColor(R.color.grafico_grasas));
        lienzo.drawArc(area, inicio, anguloGrasas, true, pincel);
    }
}
