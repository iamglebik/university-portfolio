use ogonek

-- 1. Часть с ALL: Блюда дороже самого дорогого компонента
select название, цена
from Блюдо
where цена > all (
    select цена from Компонент
)
order by цена desc

-- 2. Часть с EXISTS: Блюда, у которых заполнен рецепт
select б.название
from Блюдо б
where exists (
    select 1 
    from Блюдо 
    where код_блюда = б.код_блюда and рецепт is not null and рецепт <> ''
)