import React, { useState, useEffect } from "react";
import "./styles.css";
import List from '@mui/material/List';
import ListItem from '@mui/material/ListItem';
import ListItemText from '@mui/material/ListItemText';
import TextField from '@mui/material/TextField';
import Paper from '@mui/material/Paper';

function MySearch() {
  const [searchTerm, setSearchTerm] = useState("");
  const [filteredItems, setFilteredItems] = useState([]);
  
  const allItems = window.lab1models.myDataModel() || [];

  useEffect(() => {
    if (searchTerm.trim() === "") {
      setFilteredItems([]);
      return;
    }

    const lowerCaseTerm = searchTerm.toLowerCase();
    const filtered = allItems
      .filter(item => item.name.toLowerCase().includes(lowerCaseTerm))
      .sort((a, b) => a.name.localeCompare(b.name));

    setFilteredItems(filtered);
  }, [searchTerm]);

  const handleSearchChange = (event) => {
    setSearchTerm(event.target.value); 
  };

  return (
    <Paper style={{ padding: '20px', maxWidth: '500px', margin: '20px auto' }}>
      <h2>Поиск автомобилей</h2>
      
      <TextField
        label="Введите название автомобиля"
        variant="outlined"
        fullWidth
        value={searchTerm}
        onChange={handleSearchChange}
        margin="normal"
        placeholder="Например: 'BMW'"
      />

      <div style={{ marginTop: '20px' }}>
        <strong>Искомая подстрока: {searchTerm || ' (пусто)'}</strong>
      </div>

      {filteredItems.length > 0 ? (
        <List>
          {filteredItems.map((item) => (
            <ListItem key={item.id} divider>
              <ListItemText primary={item.name} />
            </ListItem>
          ))}
        </List>
      ) : (
        searchTerm.trim() !== "" && (
          <p style={{ color: 'gray', marginTop: '10px' }}>
            Совпадений не найдено
          </p>
        )
      )}
    </Paper>
  );
}

export default MySearch;