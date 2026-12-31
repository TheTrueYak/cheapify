package net.yak.cheapify.mixin;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

	@WrapOperation(method = "apply(Ljava/util/Map;Lnet/minecraft/resource/ResourceManager;Lnet/minecraft/util/profiler/Profiler;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/recipe/RecipeManager;deserialize(Lnet/minecraft/util/Identifier;Lcom/google/gson/JsonObject;)Lnet/minecraft/recipe/Recipe;"))
	private static Recipe<?> cheapify$sanitizeRecipes(Identifier id, JsonObject json, Operation<Recipe<?>> original) {
		Recipe<?> recipe = original.call(id, json);
		if (recipe instanceof ShapedRecipe shapedRecipe) {
			String key = shapedRecipe.output.getItem().getTranslationKey();
			if (key.contains("slab")) {
				shapedRecipe.output.setCount(4);
				if (shapedRecipe.input.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.input.data.get();
					List<String> pattern = new ArrayList<>();
					pattern.add(data.pattern().getFirst().substring(0, 2));
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("stair")) {
				shapedRecipe.output.setCount(4);
				if (!shapedRecipe.input.isEmpty()) {
					DefaultedList<Ingredient> input = shapedRecipe.input;
					List<Ingredient> pattern = new ArrayList<>();
					pattern.addAll(input);
					pattern.removeLast();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("trapdoor")) {
				if (shapedRecipe.input.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.input.data.get();
					if (shapedRecipe.output.getCount() != 1) { // for wooden trapdoor crafting recipes only
						shapedRecipe.output.setCount(12);
						List<String> pattern = new ArrayList<>(data.pattern());
						pattern.removeLast();
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
					}
					else if (data.key().size() == 1) { // ensures that the trapdoor recipe uses only one material (meant for crafting, not conversion)
						shapedRecipe.output.setCount(8); // for non wooden trapdoor crafting recipes (like metal ones)
					}
				}
			}
			else if (key.contains("door") && shapedRecipe.output.getCount() > 1) {
				shapedRecipe.output.setCount(2);
				if (shapedRecipe.input.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.input.data.get();
					List<String> pattern = new ArrayList<>();
					for (String s : data.pattern()) {
						pattern.add(s.substring(0, 1));
					}
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("gate")) {
				if (shapedRecipe.input.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.input.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeFirst();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("fence")) {
				shapedRecipe.output.setCount(2);
				if (shapedRecipe.input.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.input.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeFirst();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("sign")) {
				if (shapedRecipe.output.getCount() == 3) {
					shapedRecipe.output.setCount(6);
					if (shapedRecipe.input.data.isPresent()) {
						RawShapedRecipe.Data data = shapedRecipe.input.data.get();
						List<String> pattern = new ArrayList<>(data.pattern());
						pattern.removeFirst();
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
					}
				}
				if (key.contains("hanging")) {
					shapedRecipe.output.setCount(6);
					if (shapedRecipe.input.data.isPresent()) {
						RawShapedRecipe.Data data = shapedRecipe.input.data.get();
						List<String> pattern = new ArrayList<>();
						pattern.add(" " + data.pattern().getFirst().charAt(0) + " ");
						pattern.add(data.pattern().getLast());
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
					}
				}
			}
			else if (key.contains("_wood")) {
				shapedRecipe.output.setCount(4);
			}
			else if (key.contains("pressure_plate")) {
				shapedRecipe.output.setCount(2);
				if (shapedRecipe.input.data.isPresent() && !key.contains("weighted")) {
					RawShapedRecipe.Data data = shapedRecipe.input.data.get();
                    Map<Character, Ingredient> newKey = new HashMap<>(data.key());
					char c = (char) newKey.keySet().toArray()[0]; // who in their right mind would use more than one ingredient for a pressure plate
					Ingredient oldIngredient = newKey.get(c);
					String[] ingredient = { "" };
					ItemStack[] stacks = oldIngredient.getMatchingStacks();
					for (ItemStack stack : stacks) {
						Item item = stack.getItem();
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
					}
					if (!ingredient[0].isEmpty()) {
						newKey.replace(c, oldIngredient, Ingredient.ofItems(Registries.ITEM.get(Identifier.of(ingredient[0]))));
						List<String> pattern = new ArrayList<>();
						pattern.add(data.pattern().getFirst().charAt(0) + "");
						recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(newKey, pattern), shapedRecipe.output, shapedRecipe.showNotification());
					}
				}
			}
			else if (id.getPath().equals("lightning_rod")) {
				shapedRecipe.output.setCount(2);
				if (shapedRecipe.input.data.isPresent()) {
					RawShapedRecipe.Data data = shapedRecipe.input.data.get();
					List<String> pattern = new ArrayList<>(data.pattern());
					pattern.removeLast();
					recipe = new ShapedRecipe(shapedRecipe.getGroup(), shapedRecipe.getCategory(), RawShapedRecipe.create(data.key(), pattern), shapedRecipe.output, shapedRecipe.showNotification());
				}
			}
			else if (key.contains("lantern")) {
				shapedRecipe.output.setCount(4);
			}
			else if (key.contains("chain")) {
				shapedRecipe.output.setCount(3);
			}
		}
		if (recipe instanceof ShapelessRecipe shapelessRecipe) {
			String key = shapelessRecipe.output.getItem().getTranslationKey();
			if (key.contains("button")) {
				shapelessRecipe.output.setCount(4);
			}
		}
		return recipe;
	}

}