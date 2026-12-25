import React, { useState, useEffect } from "react"; 
import "./styles.css";

/**
 * Since this component shows code we include the https://prismjs.com/
 * formatter. We invoke it by labelling code blocks with class="language-jsx"
 */
import Prism from "prismjs";
import "prismjs/components/prism-jsx.js";
import "../../node_modules/prismjs/themes/prism.css";



// React Components are subclass of React.Component.
function Example() {
  // Components have a special property named "state" that holds state. We can
  // initialize it here. We read the example model data into the state
  // variable 'name'.
  const [name] = useState(window.lab1models.exampleModel().name);
  const [counter, setCounter] = useState(0);
  const [inputValue, setInputValue] = useState("");
  const [buttonWasClicked, setButtonWasClicked] = useState("");
  const [motto, setMotto] = useState(" Первый React компонент");

  // React events are called directly from DOM event handlers so we cannot
  // directly call the methods of this class. We generate new functions that
  // handle the event by just calling the method that handles the event.
  // Note: A commmon idiom in React code is to use JavaScript bind() to smash
  // the method to accomplish this passthrough to the method:
  //      this.handleChange = this.handleChange.bind(this);

  // React components have several "lifecycle functions"
  // https://reactjs.org/docs/react-component.html that are used to inform the
  // Component of interesting events.

  // componentDidMount - Called when Component is activiated
  useEffect(() => {
    // To demonstate state updating we define a function that increments the
    // counter state and instruct the DOM to call it every 2 seconds.
    /* eslint-disable react/no-access-state-in-setstate */
    const timerID = setInterval(() => {
      setCounter(prev => prev + 1);
    }, 2 * 1000);

    // Trigger the code coloring
    Prism.highlightAll();

    // componentWillUnmount - Called when Component is deactivated.
    // We need to tell the DOM to stop calling us otherwise React will complain
    // when we call setState on an unmounted component.
    return () => {
      clearInterval(timerID);
    };
  }, []);

  // Method called when the input box is typed into.
  const handleMotto = (event) => {
    setMotto(event.target.value);
  };

  const handleChange = (event) => {
    setInputValue(event.target.value);
  };

  const handleButtonClick = () => {
    setButtonWasClicked("Button was clicked!");
  };

  return (
    <div className="container Example">
      <h1>lab1 React.js Example</h1>

      <div className="motto-update">
        {
          motto
        }
      </div>

      <div className="lab1-example-output">
        <label htmlFor="mottoId">Change the motto:</label>
        <input
          id="mottoId"
          type="text"
          value={motto}
          onChange={handleMotto}
        />
      </div>

      <p>
        This view is an example of a &nbsp;
        <a
          href="https://react.dev/reference/react/Component"
          target="_blank"
          rel="noopener noreferrer"
        >
          React.js Component
        </a>
        &nbsp; named <span className="lab1-code-name">Example</span>. It is
        located in the file <code>components/Example/index.jsx</code>. It
        looks like a JavaScript class named Example that has a method named
        named <span className="lab1-code-name">render</span>, which appears
        to written in something that looks like HTML.
      </p>
      <p>
        It is actually written in a language named &nbsp;
        <a
          href="https://reactjs.org/docs/introducing-jsx.html"
          target="_blank"
          rel="noopener noreferrer"
        >
          JSX
        </a>
        &nbsp; that is run as a preprocessor to the HTML-like language to
        JavaScript. The generated JavaScipt is limited to calls to the
        React.js &nbsp;
        <a
          href="https://reactjs.org/docs/react-api.html#createelement"
          target="_blank"
          rel="noopener noreferrer"
        >
          createElement
        </a>
        &nbsp; function which allow us to write something that looks like HTML
        to describe what the component renders.
      </p>
      <p>
        Although JSX looks like HTML, it is not HTML. Some of the differences
        are necessary due to embeddding in JavaScript. For example, rather
        than <code>class=</code> we use <code>className=</code> (class is a
        JavaScript keyword). Although it is possible to interleave JavaScript
        and JSX code, care is needed since contents of JSX tags are processed
        into arguments to a function limiting what can be done as will be seen
        below.
      </p>

      <h3>Template substitution</h3>

      <p>
        JSX treats text inside of parentheses (e.g.{" "}
        <code>{"{JavaScriptExpression}"}</code>) as templates where the
        JavaScript expression is evaluated in the context of the current
        function and whose value replaces the template in the string. The
        expression can evaluate to a JavaScript string or value from a JSX
        expression. This feature allows component&apos;s specification to use
        templated HTML.
      </p>

      <p>
        The Example class constructor sets the object&apos;s property{" "}
        <code>state.name</code> (see the assignment to{" "}
        <code>this.state.name</code> in <code>Example.jsx</code>) from the
        model in the DOM which has a value of &ldquo; {name}
        &rdquo; so:
      </p>
      <pre className="lab1-example-code">
        <code className="language-jsx">
          {`<p>My name is "{name}".</p>`}
        </code>
      </pre>
      <p>should render as:</p>
      <p className="lab1-example-output">
        My name is &ldquo; {name} &rdquo;.
      </p>

      <div>
        <p>Counter: {counter}</p>
      </div>

      <div>
        <input
          type="text"
          value={inputValue}
          onChange={handleChange}
          placeholder="Type something..."
        />
        <button onClick={handleButtonClick}>Click me</button>
        <p>{buttonWasClicked}</p>
      </div>
    </div>
  );
}

export default Example;