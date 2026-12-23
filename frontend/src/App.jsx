import { useEffect, useState } from "react";
import "./App.css";

const API_URL = "https://mathematical-expression-api.onrender.com/evaluate";

function App() {
  const [expression, setExpression] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const [history, setHistory] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("expressionHistory")) || [];
    } catch {
      return [];
    }
  });

  useEffect(() => {
    localStorage.setItem(
        "expressionHistory",
        JSON.stringify(history)
    );
  }, [history]);

  const addToExpression = (value) => {
    setExpression((current) => {
      if (current.length >= 250) {
        return current;
      }

      return current + value;
    });

    setError("");
    setResult(null);
  };

  const clearExpression = () => {
    setExpression("");
    setResult(null);
    setError("");
  };

  const deleteLast = () => {
    setExpression((current) => current.slice(0, -1));
    setResult(null);
    setError("");
  };

  const evaluateExpression = async () => {
    const trimmedExpression = expression.trim();

    if (!trimmedExpression) {
      setError("Please enter an expression.");
      setResult(null);
      return;
    }

    setLoading(true);
    setError("");
    setResult(null);

    try {
      const response = await fetch(API_URL, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          expression: trimmedExpression,
        }),
      });

      const contentType =
          response.headers.get("content-type") || "";

      let data;

      if (contentType.includes("application/json")) {
        data = await response.json();
      } else {
        data = await response.text();
      }

      if (!response.ok) {
        const message =
            typeof data === "string"
                ? data
                : data.message ||
                "Unable to evaluate expression.";

        setError(message);
        return;
      }

      setResult(data.result);

      const historyItem = {
        expression: data.expression,
        result: data.result,
      };

      setHistory((current) => {
        const filtered = current.filter(
            (item) =>
                item.expression !== data.expression
        );

        return [
          historyItem,
          ...filtered,
        ].slice(0, 5);
      });
    } catch {
      setError(
          "Unable to connect to the API. Make sure the Ktor server is running."
      );
    } finally {
      setLoading(false);
    }
  };

  const handleKeyDown = (event) => {
    if (event.key === "Enter") {
      evaluateExpression();
    }

    if (event.key === "Escape") {
      clearExpression();
    }
  };

  const useHistoryExpression = (item) => {
    setExpression(item.expression);
    setResult(null);
    setError("");
  };

  return (
      <div className="app">

        {/* Background Video */}
        <div
            className="video-background"
            aria-hidden="true"
        >
          <video
              autoPlay
              muted
              loop
              playsInline
          >
            <source
                src="/mathbackground.mp4"
                type="video/mp4"
            />
          </video>

          <div className="video-overlay"></div>
        </div>

        {/* Main Content */}
        <main className="calculator">

          {/* Header */}
          <header className="app-header">

            <div className="brand">

              <div className="brand-icon">
                ∑
              </div>

              <div className="brand-text">
                <h1>
                  Math Expression API
                </h1>

                <p>
                  Parse · Validate · Evaluate
                </p>
              </div>

            </div>

            <div className="status">
              <span className="status-dot"></span>
              API Client
            </div>

          </header>


          {/* Display */}
          <section className="display">

            <div className="display-top">

            <span>
              Expression
            </span>

              <span className="character-count">
              {expression.length}/250
            </span>

            </div>


            <input
                className="expression-input"
                value={expression}
                onChange={(event) => {

                  if (
                      event.target.value.length <= 250
                  ) {
                    setExpression(
                        event.target.value
                    );

                    setResult(null);
                    setError("");
                  }

                }}
                onKeyDown={handleKeyDown}
                placeholder="Enter an expression..."
                aria-label="Mathematical expression"
            />


            <div className="result-area">

              {loading ? (

                  <div className="result-placeholder">
                    <span className="spinner"></span>
                    Evaluating...
                  </div>

              ) : result !== null ? (

                  <>
                <span className="result-label">
                  Result
                </span>

                    <strong className="result-value">
                      {result}
                    </strong>
                  </>

              ) : (

                  <span className="result-placeholder">
                Your result will appear here
              </span>

              )}

            </div>

          </section>


          {/* Error */}
          {error && (

              <div className="error-message">

                <span>!</span>

                {error}

              </div>

          )}


          {/* Keypad */}
          <section className="keypad">

            <button
                onClick={() =>
                    addToExpression("7")
                }
            >
              7
            </button>

            <button
                onClick={() =>
                    addToExpression("8")
                }
            >
              8
            </button>

            <button
                onClick={() =>
                    addToExpression("9")
                }
            >
              9
            </button>

            <button
                className="operator"
                onClick={() =>
                    addToExpression("/")
                }
            >
              ÷
            </button>


            <button
                onClick={() =>
                    addToExpression("4")
                }
            >
              4
            </button>

            <button
                onClick={() =>
                    addToExpression("5")
                }
            >
              5
            </button>

            <button
                onClick={() =>
                    addToExpression("6")
                }
            >
              6
            </button>

            <button
                className="operator"
                onClick={() =>
                    addToExpression("*")
                }
            >
              ×
            </button>


            <button
                onClick={() =>
                    addToExpression("1")
                }
            >
              1
            </button>

            <button
                onClick={() =>
                    addToExpression("2")
                }
            >
              2
            </button>

            <button
                onClick={() =>
                    addToExpression("3")
                }
            >
              3
            </button>

            <button
                className="operator"
                onClick={() =>
                    addToExpression("-")
                }
            >
              −
            </button>


            <button
                className="bracket"
                onClick={() =>
                    addToExpression("(")
                }
            >
              (
            </button>

            <button
                onClick={() =>
                    addToExpression("0")
                }
            >
              0
            </button>

            <button
                className="bracket"
                onClick={() =>
                    addToExpression(")")
                }
            >
              )
            </button>

            <button
                className="operator"
                onClick={() =>
                    addToExpression("+")
                }
            >
              +
            </button>

          </section>


          {/* Controls */}
          <div className="controls">

            <button
                className="secondary-button"
                onClick={clearExpression}
            >
              AC
            </button>

            <button
                className="secondary-button"
                onClick={deleteLast}
            >
              ⌫
            </button>

            <button
                className="evaluate-button"
                onClick={evaluateExpression}
            >
              {loading
                  ? "Evaluating..."
                  : "= Evaluate"}
            </button>

          </div>


          {/* Examples */}
          <section className="examples">

            <div className="section-title">
              Quick examples
            </div>

            <div className="example-list">

              <button
                  onClick={() =>
                      setExpression("2+3*4")
                  }
              >
                2 + 3 × 4
              </button>

              <button
                  onClick={() =>
                      setExpression("(10-2)/4")
                  }
              >
                (10 − 2) ÷ 4
              </button>

              <button
                  onClick={() =>
                      setExpression("5*(3+2)")
                  }
              >
                5 × (3 + 2)
              </button>

            </div>

          </section>


          {/* History */}
          {history.length > 0 && (

              <section className="history">

                <div className="section-title">
                  Recent expressions
                </div>

                <div className="history-list">

                  {history.map(
                      (item, index) => (

                          <button
                              className="history-item"
                              key={`${item.expression}-${index}`}
                              onClick={() =>
                                  useHistoryExpression(item)
                              }
                          >

                    <span>
                      {item.expression}
                    </span>

                            <strong>
                              = {item.result}
                            </strong>

                          </button>

                      )
                  )}

                </div>

              </section>

          )}


          {/* Footer */}
          <footer>

          <span>
            Math Expression API
          </span>

            <span>
            Powered by Ktor
          </span>

          </footer>

        </main>

      </div>
  );
}

export default App;