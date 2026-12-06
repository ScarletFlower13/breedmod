package com.example.breedmod;

import com.cobblemon.mod.common.api.pokemon.egg.EggGroup;
import com.cobblemon.mod.common.pokemon.Gender;
import com.cobblemon.mod.common.pokemon.Pokemon;

import java.util.Set;

/** 第一阶段只做能繁殖与否的判定，遗传计算放到第二阶段。 */
public final class BreedingRules {

    private BreedingRules() {
    }

    /** @return null 表示可以繁殖，否则返回给玩家看的原因。 */
    public static String validate(Pokemon first, Pokemon second) {
        if (first == second) {
            return "不能和同一只宝可梦繁殖。";
        }

        Set<EggGroup> firstGroups = first.getSpecies().getEggGroups();
        Set<EggGroup> secondGroups = second.getSpecies().getEggGroups();

        if (firstGroups.contains(EggGroup.UNDISCOVERED) || secondGroups.contains(EggGroup.UNDISCOVERED)) {
            return "未发现蛋组的宝可梦不能繁殖。";
        }

        boolean dittoInvolved = firstGroups.contains(EggGroup.DITTO) || secondGroups.contains(EggGroup.DITTO);
        if (dittoInvolved) {
            if (firstGroups.contains(EggGroup.DITTO) && secondGroups.contains(EggGroup.DITTO)) {
                return "两只百变怪不能繁殖。";
            }
            return null;
        }

        if (first.getGender() == second.getGender()) {
            return "两只宝可梦性别相同，无法繁殖。";
        }
        if (first.getGender() == Gender.GENDERLESS || second.getGender() == Gender.GENDERLESS) {
            return "无性别宝可梦只能和百变怪繁殖。";
        }

        boolean shareGroup = false;
        for (EggGroup group : firstGroups) {
            if (secondGroups.contains(group)) {
                shareGroup = true;
                break;
            }
        }
        if (!shareGroup) {
            return "两只宝可梦没有共同蛋组，无法繁殖。";
        }

        return null;
    }
}
