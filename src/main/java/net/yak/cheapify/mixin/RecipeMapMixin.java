package net.yak.cheapify.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.*;
import net.yak.cheapify.Cheapify;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(RecipeMap.class)
public abstract class RecipeMapMixin {

	@WrapOperation(method = "lambda$create$0", at = @At(value = "NEW", target = "(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/item/crafting/Recipe;)Lnet/minecraft/world/item/crafting/RecipeHolder;"))
	private static RecipeHolder<? extends Recipe<?>> cheapify$sanitizeRecipes(ResourceKey<?> id, Recipe<?> recipe, Operation<RecipeHolder<?>> original) {
		if (recipe instanceof ShapedRecipe shapedRecipe) {
			String key = shapedRecipe.result.item().value().getDescriptionId();
			if (key.contains("slab")) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					List<String> pattern = new ArrayList<>();
					pattern.add(data.pattern().getFirst().substring(0, 2));
					recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(4));
				}
			}
			else if (key.contains("stair")) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeLast();
					recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(4));
				}
			}
			else if (key.contains("trapdoor")) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					if (shapedRecipe.result.count() != 1) { // for wooden trapdoor crafting recipes only
						List<String> pattern = new ArrayList<>(data.pattern());
						pattern.removeLast();
						recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(12));
					}
					else if (data.key().size() == 1) { // ensures that the trapdoor recipe uses only one material (meant for crafting, not conversion)
						recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, shapedRecipe.pattern, shapedRecipe.result.withCount(8)); // for non wooden trapdoor crafting recipes (like metal ones)
					}
				}
			}
			else if (key.contains("door") && shapedRecipe.result.count() > 1) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					List<String> pattern = new ArrayList<>();
					for (String s : data.pattern()) {
						pattern.add(s.substring(0, 1));
					}
					recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(2));
				}
			}
			else if (key.contains("gate")) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeFirst();
					recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result);
				}
			}
			else if (key.contains("fence")) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeFirst();
					recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(2));
				}
			}
			else if (key.contains("sign")) {
				if (shapedRecipe.result.count() == 3) {
					if (shapedRecipe.pattern.data.isPresent()) {
						ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
						List<String> pattern = new ArrayList<>(data.pattern());
						pattern.removeFirst();
						recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(6));
					}
				}
				if (key.contains("hanging")) {
					if (shapedRecipe.pattern.data.isPresent()) {
						ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
						List<String> pattern = new ArrayList<>();
						pattern.add(" " + data.pattern().getFirst().charAt(0) + " ");
						pattern.add(data.pattern().getLast());
						recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(6));
					}
				}
			}
			else if (key.contains("_shelf")) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					Map<Character, Ingredient> newKey = new HashMap<>(data.key());
					if (newKey.size() > 1) {
						for (int i = 0; i < newKey.size(); i++) {
							char c = (char) newKey.keySet().toArray()[i];
							if (c != data.pattern().getFirst().charAt(0)) {
								newKey.remove(c);
							}
						}
					}
					List<String> pattern = new ArrayList<>();
					pattern.add(data.pattern().getFirst().substring(0, 2));
					recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(6));
				}
			}
			else if (key.contains("_wood")) {
				recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, shapedRecipe.pattern, shapedRecipe.result.withCount(4));
			}
			else if (key.contains("pressure_plate")) {
				if (shapedRecipe.pattern.data.isPresent() && !key.contains("weighted")) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
                    Map<Character, Ingredient> newKey = new HashMap<>(data.key());
					char c = (char) newKey.keySet().toArray()[0]; // who in their right mind would use more than one ingredient for a pressure plate
					Ingredient oldIngredient = newKey.get(c);
					String[] ingredient = { "" };
					oldIngredient.values.forEach(itemRegistryEntry -> {
						Item item = itemRegistryEntry.value();
						String ingredientKey = item.getDescriptionId();
						String namespace = ingredientKey.substring(ingredientKey.indexOf(".") + 1, ingredientKey.lastIndexOf("."));
						String path = ingredientKey.substring(ingredientKey.lastIndexOf(".") + 1) + "_slab";
						String woodPath = ingredientKey.substring(ingredientKey.lastIndexOf(".") + 1).replaceAll("planks", "slab");
						Identifier ingredientId = Identifier.fromNamespaceAndPath(namespace, path);
						Identifier woodIngredientId = Identifier.fromNamespaceAndPath(namespace, woodPath);
						Cheapify.LOGGER.info("for: " + itemRegistryEntry.value().getDescriptionId());
						if (BuiltInRegistries.ITEM.containsKey(ingredientId)) {
							ingredient[0] = ingredientId.toString();
							Cheapify.LOGGER.info("added");
						}
						else if (BuiltInRegistries.ITEM.containsKey(woodIngredientId)) {
							ingredient[0] = woodIngredientId.toString();
							Cheapify.LOGGER.info("added wood");
						}
					});
					if (!ingredient[0].isEmpty()) {
						newKey.replace(c, oldIngredient, Ingredient.of(BuiltInRegistries.ITEM.getValue(Identifier.parse(ingredient[0]))));
						List<String> pattern = new ArrayList<>();
						pattern.add(data.pattern().getFirst().charAt(0) + "");
						recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(newKey, pattern), shapedRecipe.result.withCount(2));
						Cheapify.LOGGER.info("made it with " + ingredient[0]);
					}
				}
			}
			else if (id.identifier().getPath().equals("lightning_rod")) {
				if (shapedRecipe.pattern.data.isPresent()) {
					ShapedRecipePattern.Data data = shapedRecipe.pattern.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeLast();
					recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, ShapedRecipePattern.of(data.key(), pattern), shapedRecipe.result.withCount(2));				}
			}
			else if (key.contains("lantern")) {
				recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, shapedRecipe.pattern, shapedRecipe.result.withCount(4));
			}
			else if (key.contains("chain")) {
				recipe = new ShapedRecipe(shapedRecipe.commonInfo, shapedRecipe.bookInfo, shapedRecipe.pattern, shapedRecipe.result.withCount(3));
			}
		}
		if (recipe instanceof ShapelessRecipe shapelessRecipe) {
			String key = shapelessRecipe.result.item().value().getDescriptionId();
			if (key.contains("button")) {
				recipe = new ShapelessRecipe(shapelessRecipe.commonInfo, shapelessRecipe.bookInfo, shapelessRecipe.result.withCount(4), shapelessRecipe.ingredients);
			}
		}
		return original.call(id, recipe);
	}


}