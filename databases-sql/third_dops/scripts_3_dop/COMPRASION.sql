use ogonek

-- Блюда дороже средней цены
select название, цена 
from Блюдо
where цена > (select avg(цена) from Блюдо)
order by цена desc