package net.yak.cheapify.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.item.Item;
import net.minecraft.recipe.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(ServerRecipeManager.class)
public abstract class ServerRecipeManagerMixin {

	@WrapMethod(method = "method_64689")
	private static void cheapify$sanitizeRecipes(List<?> list, Identifier id, Recipe<?> recipe, Operation<Void> original) {
		if (recipe instanceof ShapedRecipe shapedRecipe) {
			String key = shapedRecipe.result.getItem().getTranslationKey();
			if (key.contains("slab")) {
				shapedRecipe.result.setCount(4);
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
					List<String> pattern = new ArrayList<>();
					pattern.add(data.pattern().getFirst().substring(0, 2));
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("stair")) {
				shapedRecipe.result.setCount(4);
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeLast();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("trapdoor")) {
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
					if (shapedRecipe.result.getCount() != 1) { // for wooden trapdoor crafting recipes only
						shapedRecipe.result.setCount(12);
						List<String> pattern = new ArrayList<>(data.pattern());
						pattern.removeLast();
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
					}
					else if (data.key().size() == 1) { // ensures that the trapdoor recipe uses only one material (meant for crafting, not conversion)
						shapedRecipe.result.setCount(8); // for non wooden trapdoor crafting recipes (like metal ones)
					}
				}
			}
			else if (key.contains("door") && shapedRecipe.result.getCount() > 1) {
				shapedRecipe.result.setCount(2);
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
					List<String> pattern = new ArrayList<>();
					for (String s : data.pattern()) {
						pattern.add(s.substring(0, 1));
					}
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("gate")) {
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeFirst();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("fence")) {
				shapedRecipe.result.setCount(2);
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeFirst();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("sign")) {
				if (shapedRecipe.result.getCount() == 3) {
					shapedRecipe.result.setCount(6);
					if (shapedRecipe.raw.data.isPresent()) {
						RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
						List<String> pattern = new ArrayList<>(data.pattern());
						pattern.removeFirst();
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
					}
				}
				if (key.contains("hanging")) {
					shapedRecipe.result.setCount(6);
					if (shapedRecipe.raw.data.isPresent()) {
						RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
						List<String> pattern = new ArrayList<>();
						pattern.add(" " + data.pattern().getFirst().charAt(0) + " ");
						pattern.add(data.pattern().getLast());
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
					}
				}
			}
			else if (key.contains("_shelf")) {
				shapedRecipe.result.setCount(6);
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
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
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(newKey, pattern), shapedRecipe.result, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("_wood")) {
				shapedRecipe.result.setCount(4);
			}
			else if (key.contains("pressure_plate")) {
				shapedRecipe.result.setCount(2);
				if (shapedRecipe.raw.data.isPresent() && !key.contains("weighted")) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
                    Map<Character, Ingredient> newKey = new HashMap<>(data.key());
					char c = (char) newKey.keySet().toArray()[0]; // who in their right mind would use more than one ingredient for a pressure plate
					Ingredient oldIngredient = newKey.get(c);
					String[] ingredient = { "" };
					oldIngredient.getMatchingItems().forEach(itemRegistryEntry -> {
						Item item = itemRegistryEntry.value();
						String ingredientKey = item.getTranslationKey();
						String namespace = ingredientKey.substring(ingredientKey.indexOf(".") + 1, ingredientKey.lastIndexOf("."));
						String path = ingredientKey.substring(ingredientKey.lastIndexOf(".") + 1) + "_slab";
						String woodPath = ingredientKey.substring(ingredientKey.lastIndexOf(".") + 1).replaceAll("planks", "slab");
						Identifier ingredientId = Identifier.of(namespace, path);
						Identifier woodIngredientId = Identifier.of(namespace, woodPath);
						if (Registries.ITEM.containsId(ingredientId)) {
							ingredient[0] = ingredientId.toString();
						}
						else if (Registries.ITEM.containsId(woodIngredientId)) {
							ingredient[0] = woodIngredientId.toString();
						}
					});
					if (!ingredient[0].isEmpty()) {
						newKey.replace(c, oldIngredient, Ingredient.ofItem(Registries.ITEM.get(Identifier.of(ingredient[0]))));
						List<String> pattern = new ArrayList<>();
						pattern.add(data.pattern().getFirst().charAt(0) + "");
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(newKey, pattern), shapedRecipe.result, shapedRecipe.showNotification());
					}
				}
			}
			else if (id.getPath().equals("lightning_rod")) {
				shapedRecipe.result.setCount(2);
				if (shapedRecipe.raw.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.raw.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeLast();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.result, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("lantern")) {
				shapedRecipe.result.setCount(4);
			}
			else if (key.contains("chain")) {
				shapedRecipe.result.setCount(3);
			}
		}
		if (recipe instanceof ShapelessRecipe shapelessRecipe) {
			String key = shapelessRecipe.result.getItem().getTranslationKey();
			if (key.contains("button")) {
				shapelessRecipe.result.setCount(4);
			}
		}
		original.call(list, id, recipe);
	}


}