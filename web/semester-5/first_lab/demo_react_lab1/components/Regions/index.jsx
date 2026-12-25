import React, { useState, useEffect } from "react";
import "./styles.css";
import List from '@mui/material/List';
import ListItem from '@mui/material/ListItem';
import ListItemText from '@mui/material/ListItemText';
import TextField from '@mui/material/TextField';
import Paper from '@mui/material/Paper';

function Regions() {
  const [searchTerm, setSearchTerm] = useState("");
  const [filteredRegions, setFilteredRegions] = useState([]);
  
  const allRegions = window.lab1models.regionsModel() || [];

  useEffect(() => {
    if (searchTerm.trim() === "") {
      setFilteredRegions([]);
      return;
    }

    const lowerCaseTerm = searchTerm.toLowerCase();
    const filtered = allRegions
      .filter(region => region.toLowerCase().includes(lowerCaseTerm))
      .sort();

    setFilteredRegions(filtered);
  }, [searchTerm]);

  const handleSearchChange = (event) => {
    setSearchTerm(event.target.value);
  };

  return (
    <Paper style={{ padding: '20px', maxWidth: '500px', margin: '20px auto' }}>
      <h2>Поиск по областям Беларуси</h2>
      
      <TextField
        label="Введите подстроку для поиска"
        variant="outlined"
        fullWidth
        value={searchTerm}
        onChange={handleSearchChange}
        margin="normal"
        placeholder="Например: 'нс'"
      />

      <div style={{ marginTop: '20px' }}>
        <strong>Искомая подстрока: {searchTerm || ' (пусто)'}</strong>
      </div>

      {filteredRegions.length > 0 ? (
        <List>
          {filteredRegions.map((region, index) => (
            <ListItem key={index} divider>
              <ListItemText primary={region} />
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

export default Regions;