import React from "react";
import ReactDOM from "react-dom";
import { HashRouter, Switch, Route, Link, Redirect } from "react-router-dom";
import {
  AppBar,
  Toolbar,
  Typography,
  Grid,
  List,
  ListItem,
  ListItemText,
  Paper,
} from "@mui/material";
import "./styles/main.css";

import Example from "./components/Example";
import Regions from "./components/Regions";
import MySearch from "./components/MySearch";

ReactDOM.render(
  <HashRouter>
    <AppBar position="static">
      <Toolbar>
        <Typography variant="h6">Лабораторная работа №1</Typography>
      </Toolbar>
    </AppBar>

    <Grid container spacing={2} style={{ marginTop: 20, padding: 10 }}>

      <Grid item xs={3}>
        <Paper style={{ padding: 10 }}>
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

      <Grid item xs={9}>
        <Switch>
          <Route path="/example" component={Example} />
          <Route path="/regions" component={Regions} />
          <Route path="/mysearch" component={MySearch} />
          <Redirect from="/" to="/example" />
        </Switch>
      </Grid>

    </Grid>
  </HashRouter>,
  document.getElementById("reactapp")
);