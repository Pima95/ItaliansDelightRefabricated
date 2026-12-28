# Called exactly once per dish's invisible tracking advancement.
scoreboard players add @s id_dishes 1
execute if score @s id_dishes matches 25.. run advancement grant @s only italiansdelight:introduction/grandmas_kitchen
execute if score @s id_dishes matches 113.. run advancement grant @s only italiansdelight:introduction/master_chef
