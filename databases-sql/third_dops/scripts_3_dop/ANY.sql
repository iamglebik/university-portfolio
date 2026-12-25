use ogonek

-- Блюда дороже хотя бы одного блюда белорусской кухни (ANY)
select название, цена, кухня_код
from Блюдо
where цена > any (
    select цена 
    from Блюдо 
    where кухня_код = 'BEL'
)
order by цена