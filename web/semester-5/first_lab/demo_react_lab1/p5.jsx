import React from "react";
import ReactDOM from "react-dom";
import { HashRouter, Route, Switch, Link } from "react-router-dom";

import AppBar from '@mui/material/AppBar';
import Toolbar from '@mui/material/Toolbar';
import Typography from '@mui/material/Typography';
import Grid from '@mui/material/Grid';
import List from '@mui/material/List';
import ListItem from '@mui/material/ListItem';
import ListItemText from '@mui/material/ListItemText';
import Paper from '@mui/material/Paper';
import Box from '@mui/material/Box';

import Example from "./components/Example";
import Regions from "./components/Regions";
import MySearch from "./components/MySearch";

function App() {
  return (
    <HashRouter>
      <div>
        {/* App Bar - заголовок приложения */}
        <AppBar position="static">
          <Toolbar>
            <Typography variant="h6" component="div" sx={{ flexGrow: 1 }}>
              Лабораторная работа №1 - React SPA
            </Typography>
          </Toolbar>
        </AppBar>

        {/* Grid - макет страницы */}
        <Grid container spacing={2} style={{ padding: '20px' }}>
          
          {/* Боковая колонка со ссылками */}
          <Grid item xs={3}>
            <Paper style={{ padding: '10px' }}>
              <Typography variant="h6" style={{ padding: '10px' }}>
                Компоненты
              </Typography>
              <List>
                <ListItem button component={Link} to="/example">
                  <ListItemText primary="Example" />
                </ListItem>
                <ListItem button component={Link} to="/regions">
                  <ListItemText primary="Regions" />
                </ListItem>
                <ListItem button component={Link} to="/mysearch">
                  <ListItemText primary="MySearch" />
                </ListItem>
              </List>
            </Paper>
          </Grid>

          {/* Центральная область контента */}
          <Grid item xs={9}>
            <Paper style={{ padding: '20px', minHeight: '400px' }}>
              <Switch>
                <Route exact path="/">
                  <Typography variant="h5">
                    Выберите компонент из меню слева
                  </Typography>
                </Route>
                <Route exact path="/example">
                  <Example />
                </Route>
                <Route path="/regions">
                  <Regions />
                </Route>
                <Route path="/mysearch">
                  <MySearch />
                </Route>
              </Switch>
            </Paper>
          </Grid>

        </Grid>
      </div>
    </HashRouter>
  );
}

ReactDOM.render(<App />, document.getElementById("reactapp"));