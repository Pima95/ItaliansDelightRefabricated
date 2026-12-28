# Derive count from persistent, unique placement trackers.
scoreboard players set @s id_table 0
execute if entity @s[advancements={italiansdelight:table/tracking/cooked_pizza=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/lasagna=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/pasta_al_forno=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/pollo_alla_cacciatora=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/pollo_alla_diavola=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/frittata_di_patate=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/frittata_al_formaggio=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/frittata_con_pancetta=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/salsiccia_funghi_e_patate=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/cold_cuts_board=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/cheese_board=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/mixed_board=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/almond_cake=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/cherry_tart=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/tiramisu=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/panettone=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/pandoro=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/ciambellone=true}] run scoreboard players add @s id_table 1
execute if entity @s[advancements={italiansdelight:table/tracking/christmas_dessert_platter=true}] run scoreboard players add @s id_table 1
execute if score @s id_table matches 1.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_01=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_01
execute if score @s id_table matches 2.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_02=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_02
execute if score @s id_table matches 3.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_03=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_03
execute if score @s id_table matches 4.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_04=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_04
execute if score @s id_table matches 5.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_05=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_05
execute if score @s id_table matches 6.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_06=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_06
execute if score @s id_table matches 7.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_07=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_07
execute if score @s id_table matches 8.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_08=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_08
execute if score @s id_table matches 9.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_09=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_09
execute if score @s id_table matches 10.. if entity @s[advancements={italiansdelight:table/italian_feast={dish_10=false}}] run advancement grant @s only italiansdelight:table/italian_feast dish_10
