function ShowMenu(MenuItemsA, ParentElem, isSubmenu) {
    if (!MenuItemsA || !MenuItemsA.length) return;
    if (!ParentElem) return;
    
    var menuList = document.createElement('ul');
    menuList.className = isSubmenu ? 'submenu' : 'horizontal-menu';
    
    for (var i = 0; i < MenuItemsA.length; i++) {
        var item = MenuItemsA[i];
        var li = document.createElement('li');
        li.className = isSubmenu ? 'submenu-item' : 'menu-item';
        
        if (item.submenu && item.submenu.length > 0) {
            li.classList.add('has-submenu');
        }
        
        var link = document.createElement('a');
        link.textContent = item.name;
        link.href = '#';
        
        (function(currentItem, currentLi) {
            link.onclick = function(e) {
                e.preventDefault();
                e.stopPropagation();
                
                if (currentItem.submenu && currentItem.submenu.length > 0) {
                    
                    if (typeof showInfo === 'function') {
                        showInfo(currentItem.name, currentItem.info || 'Раздел меню');
                    }
                    
                    var existingSubmenu = currentLi.querySelector(':scope > .submenu');
                    
                    if (existingSubmenu && existingSubmenu.classList.contains('visible')) {
                        existingSubmenu.classList.remove('visible');
                    } else {
                        
                        var siblings = currentLi.parentElement.querySelectorAll(':scope > li > .submenu');
                        siblings.forEach(function(el) {
                            el.classList.remove('visible');
                        });
                        
                        if (!existingSubmenu) {
                            ShowMenu(currentItem.submenu, currentLi, true);
                            existingSubmenu = currentLi.querySelector(':scope > .submenu');
                        }
                        
                        existingSubmenu.classList.add('visible');
                        
                        if (currentLi.classList.contains('menu-item')) {
                            existingSubmenu.style.left = '0';
                            existingSubmenu.style.top = '100%';
                        } else {
                            existingSubmenu.style.left = '100%';
                            existingSubmenu.style.top = '0';
                        }
                    }
                } else {
                    if (typeof showInfo === 'function') {
                        showInfo(currentItem.name, currentItem.info || 'Информация отсутствует');
                    }
                    
                    document.querySelectorAll('.submenu').forEach(function(el) {
                        el.classList.remove('visible');
                    });
                }
            };
        })(item, li);
        
        li.appendChild(link);
        menuList.appendChild(li);
    }
    
    ParentElem.appendChild(menuList);
    
    if (!isSubmenu) {
        document.addEventListener('click', function(e) {
            if (!e.target.closest('.horizontal-menu') && !e.target.closest('.submenu')) {
                document.querySelectorAll('.submenu').forEach(function(el) {
                    el.classList.remove('visible');
                });
            }
        });
    }
    
    return menuList;
}