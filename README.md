# Cocktail Lab

Cocktail Lab is  application for storing cocktail recipes and unlocking them in a small Mix Lab puzzle

## Main idea

The app stores a list of cocktail recipes. A recipe can be one of two fixed types:

- `Classic`
- `Custom`

The type is selected when the recipe is created and cannot be changed while editing
The starter list includes locked classic cocktails such as Mojito, Gin Tonic, Sex on the Beach and etc

## Recipe fields

Each recipe has:

- name
- type
- ingredients
- instructions
- difficulty
- unlocked status

## Screens

- `Cocktail Lab`: recipe list, add button, delete action, Mix Lab button. Locked recipes are shown without ingredients
- `Recipe Details`: full recipe information for unlocked recipes, edit and delete buttons. Locked recipes hide ingredients and instructions
- `Add/Edit Recipe`: form for creating or editing a recipe
- `Mix Lab`: ingredient selector that unlocks a recipe when the selected ingredients match it
