package dev.sbb.core.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.sbb.core.state.Milestone;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class MilestoneCriterionTrigger extends SimpleCriterionTrigger<MilestoneCriterionTrigger.Instance> {
    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public void trigger(ServerPlayer player, Milestone milestone) {
        trigger(player, instance -> instance.matches(milestone));
    }

    public record Instance(Optional<ContextAwarePredicate> player, String milestone)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Instance::player),
                Codec.STRING.fieldOf("milestone").forGetter(Instance::milestone)
        ).apply(instance, Instance::new));

        public boolean matches(Milestone actual) {
            return actual.id().equals(milestone);
        }
    }
}
