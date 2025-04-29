package dev.px.leapfrog.Event.Render.Entity;

import dev.px.leapfrog.Event.Event;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;

import java.util.List;

/**
 * We are keeping the names of some of the numbers as f, g, and i
 * yarn never deobfuscated them so we don't know what they are actually called
 * I just know they have to be plugged into mixins
 * @param <T>
 */
public class RenderEntityEvent<T extends LivingEntity> extends Event {

    private final LivingEntity entity;
    private final float f;
    private final float g;
    private final MatrixStack matrixStack;
    private final VertexConsumerProvider vertexConsumerProvider;
    private final int i;
    private final RenderLayer layer;
    private final EntityModel model;
    private final List<FeatureRenderer<T, EntityModel<T>>> features;

    /**
     * @param entity
     * @param f
     * @param g
     * @param matrixStack
     * @param vertexConsumerProvider
     * @param i
     * @param model
     * @param features
     */
    public RenderEntityEvent(LivingEntity entity, float f, float g,
                             MatrixStack matrixStack,
                             VertexConsumerProvider vertexConsumerProvider,
                             int i, EntityModel model, RenderLayer layer,
                             List<FeatureRenderer<T, EntityModel<T>>> features) {
        this.entity = entity;
        this.f = f;
        this.g = g;
        this.matrixStack = matrixStack;
        this.vertexConsumerProvider = vertexConsumerProvider;
        this.i = i;
        this.model = model;
        this.layer = layer;
        this.features = features;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public float getF() {
        return f;
    }

    public float getG() {
        return g;
    }

    public MatrixStack getMatrixStack() {
        return matrixStack;
    }

    public VertexConsumerProvider getVertexConsumerProvider() {
        return vertexConsumerProvider;
    }

    public int getI() {
        return i;
    }

    public RenderLayer getLayer() {
        return layer;
    }

    public EntityModel getModel() {
        return model;
    }

    public List<FeatureRenderer<T, EntityModel<T>>> getFeatures() {
        return features;
    }
}
