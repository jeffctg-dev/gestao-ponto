package com.jeffersongomes.gestaoponto.ui.helper;

import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.Comparator;
import java.util.function.Function;

public final class FormHelper {

    private FormHelper() {
    }

    public static <T> SortedList<T> ordenarListView(ListView<T> listView,
                                                    ObservableList<T> baseList,
                                                    Comparator<T> comparator) {
        SortedList<T> sorted = new SortedList<>(baseList, comparator);
        listView.setItems(sorted);
        return sorted;
    }


    // TODO: revisar
//    ordenarListView(lvFuncionarios, funcionarios, Comparator.comparing(Funcionario::getNome));

    public static <T, R> void formatarColuna(TableColumn<T, R> coluna, Function<R, String> formatador) {
        coluna.setCellFactory(tc -> new TableCell<T, R>() {
            @Override
            protected void updateItem(R item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatador.apply(item));
                }
            }
        });
    }

    public static <T> void configurarExibicaoNomeComboBox(ComboBox<T> comboBox, Function<T, String> extractor) {
        comboBox.setCellFactory(criarCellFactory(extractor));

        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : extractor.apply(item));
            }
        });

        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(T item) {
                return item == null ? "" : extractor.apply(item);
            }

            @Override
            public T fromString(String string) {
                return null; // apenas seleção, não edição
            }
        });
    }

    public static <T> void configurarExibicaoNomeListView(ListView<T> listView, Function<T, String> extractor) {
        listView.setCellFactory(criarCellFactory(extractor));
    }

    private static <T> Callback<ListView<T>, ListCell<T>> criarCellFactory(Function<T, String> extractor) {
        return lv -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : extractor.apply(item));
            }
        };
    }


    public static void apenasLetrasMaiusculas(TextField textField) {
        // TextFormatter para validar e converter para maiúsculas
        textField.setTextFormatter(new TextFormatter<>(change -> {
            String text = change.getText();

            // permite apenas letras (com acentos) e espaço
            if (!text.matches("[\\p{L} ]*")) {
                return null;
            }

            String novoTexto = change.getControlNewText();

            // bloqueia espaço no começo
            if (novoTexto.startsWith(" ")) {
                return null;
            }

            // bloqueia dois espaços consecutivos
            if (novoTexto.contains("  ")) {
                return null;
            }

            // força maiúsculas
            change.setText(text.toUpperCase());
            return change;
        }));

        // Remove espaços no final automaticamente ao perder foco
        textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) { // perdeu o foco
                String t = textField.getText();
                if (t != null) {
                    textField.setText(t.trim());
                }
            }
        });
    }


    public static void apenasNumeros(TextField textField) {
        textField.setTextFormatter(new TextFormatter<>(change -> {
            if (change.getText().matches("[0-9]*")) {
                return change;
            }
            return null;
        }));
    }

    /**
     * Permite apenas números e limita o número máximo de caracteres.
     */
    public static void numerosComLimite(TextField textField, int limite) {
        textField.setTextFormatter(new TextFormatter<>(change -> {
            if (change.getText().matches("[0-9]*")) {
                String novoTexto = change.getControlNewText();
                if (novoTexto.length() <= limite) {
                    return change;
                }
            }
            return null; // rejeita alteração inválida
        }));
    }

    /**
     * Valida múltiplos campos obrigatórios (TextField, ComboBox ou DatePicker).
     *
     * @param campos Array de objetos a validar
     * @return true se todos preenchidos/selecionados, false caso contrário
     */
    public static boolean validarObrigatorios(Object... campos) {
        boolean todosPreenchidos = true;

        for (Object campo : campos) {
            if (campo instanceof TextField tf) {
                if (tf.getText() == null || tf.getText().trim().isEmpty()) {
                    todosPreenchidos = false;
                    break;
                }
            } else if (campo instanceof ComboBox<?> cb) {
                if (cb.getValue() == null) {
                    todosPreenchidos = false;
                    break;
                }
            } else if (campo instanceof DatePicker dp) {
                if (dp.getValue() == null) {
                    todosPreenchidos = false;
                    break;
                }
            } else {
                throw new IllegalArgumentException("Campo não suportado: " + campo.getClass());
            }
        }

        return todosPreenchidos;
    }

    public static void limparCampos(Node... campos) {
        for (Node campo : campos) {
            if (campo instanceof TextField textField) {
                textField.clear();
            } else if (campo instanceof ComboBox<?> comboBox) {
                comboBox.getSelectionModel().clearSelection();
                comboBox.setValue(null);
            } else if (campo instanceof DatePicker datePicker) {
                datePicker.setValue(null);
            } else if (campo instanceof  CheckBox checkBox) {
                checkBox.setSelected(false);
            }
        }
    }

    public static void habilitarElementos(Node... campos) {
        for (Node campo : campos) {
            if (campo instanceof  Button button) {
                button.setDisable(false);
            }
            if (campo instanceof TextField textField) {
                textField.setDisable(false);
            } else if (campo instanceof ComboBox<?> comboBox) {
                comboBox.setDisable(false);;
            } else if (campo instanceof DatePicker datePicker) {
                datePicker.setDisable(false);
            } else if (campo instanceof  RadioButton radioButton) {
                radioButton.setDisable(false);
            }
        }
    }

    public static void desabilitarElementos(Node... campos) {
        for (Node campo : campos) {
            if (campo instanceof  Button button) {
                button.setDisable(true);
            }
            if (campo instanceof TextField textField) {
                textField.setDisable(true);
            } else if (campo instanceof ComboBox<?> comboBox) {
                comboBox.setDisable(true);
            } else if (campo instanceof DatePicker datePicker) {
                datePicker.setDisable(true);
            } else if (campo instanceof  RadioButton radioButton) {
                radioButton.setDisable(true);
            }
        }
    }

    public static void configurarCampoHora(TextField textField) {
        textField.textProperty().addListener((obs, oldValue, newValue) -> {
            // Remove tudo que não for número
            String digits = newValue.replaceAll("[^\\d]", "");

            // Monta com os dois pontos
            if (digits.length() > 2) {
                digits = digits.substring(0, 2) + ":" + digits.substring(2);
            }

            // Limita no máximo a 5 caracteres
            if (digits.length() > 5) {
                digits = digits.substring(0, 5);
            }

            // Evita loop infinito de listeners
            if (!textField.getText().equals(digits)) {
                textField.setText(digits);
                textField.positionCaret(digits.length());
            }
        });
    }

}